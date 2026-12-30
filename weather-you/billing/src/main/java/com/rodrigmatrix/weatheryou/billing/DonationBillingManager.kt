package com.rodrigmatrix.weatheryou.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.rodrigmatrix.weatheryou.domain.model.DonationEntitlementContract
import com.rodrigmatrix.weatheryou.domain.model.PremiumPlanTier
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume

enum class DonationCatalogState { LOADING, AVAILABLE, UNAVAILABLE }
enum class DonationPurchaseState { IDLE, PROCESSING, PENDING, ACTIVE, FAILED }
enum class DonationRestoreState { IDLE, RESTORING, RESTORED, NO_PURCHASES, FAILED }

private const val UNKNOWN_FAILURE = "unknown"

class DonationBillingManager(
    context: Context,
    private val settingsRepository: SettingsRepository,
) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _products = MutableStateFlow<List<ProductDetails>>(emptyList())
    val products: StateFlow<List<ProductDetails>> = _products
    private val _subscriptionProducts = MutableStateFlow<List<ProductDetails>>(emptyList())
    val subscriptionProducts: StateFlow<List<ProductDetails>> = _subscriptionProducts
    private val _planTier = MutableStateFlow(PremiumPlanTier.FREE)
    val planTier: StateFlow<PremiumPlanTier> = _planTier
    private val _catalogState = MutableStateFlow(DonationCatalogState.LOADING)
    val catalogState: StateFlow<DonationCatalogState> = _catalogState
    private val _purchaseState = MutableStateFlow(DonationPurchaseState.IDLE)
    val purchaseState: StateFlow<DonationPurchaseState> = _purchaseState

    /** Why the last purchase failed, in a word for analytics. */
    @Volatile var failureReason: String = UNKNOWN_FAILURE
        private set
    private val _ownedProductIds = MutableStateFlow<Set<String>>(emptySet())
    val ownedProductIds: StateFlow<Set<String>> = _ownedProductIds
    private val _restoreState = MutableStateFlow(DonationRestoreState.IDLE)
    val restoreState: StateFlow<DonationRestoreState> = _restoreState
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready
    private val _acknowledgementIssue = MutableStateFlow(false)
    val acknowledgementIssue: StateFlow<Boolean> = _acknowledgementIssue
    private val reconciliationMutex = Mutex()
    private val catalogRefreshGeneration = AtomicLong(0)
    @Volatile private var isConnecting = false
    @Volatile private var restoreRequestedAfterConnect = false

    private val billingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    init {
        scope.launch {
            reconciliationMutex.withLock {
                _planTier.value = settingsRepository.getPremiumPlanTier().first()
            }
        }
    }

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            refresh()
            completeQueuedRestoreIfNeeded()
            return
        }
        if (isConnecting) return
        isConnecting = true
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                isConnecting = false
                _ready.value = result.responseCode == BillingClient.BillingResponseCode.OK
                if (_ready.value) {
                    refresh()
                    completeQueuedRestoreIfNeeded()
                } else {
                    _catalogState.value = DonationCatalogState.UNAVAILABLE
                    if (restoreRequestedAfterConnect) {
                        restoreRequestedAfterConnect = false
                        _restoreState.value = DonationRestoreState.FAILED
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                isConnecting = false
                _ready.value = false
                _catalogState.value = DonationCatalogState.UNAVAILABLE
                if (restoreRequestedAfterConnect) {
                    restoreRequestedAfterConnect = false
                    _restoreState.value = DonationRestoreState.FAILED
                }
                if (_restoreState.value == DonationRestoreState.RESTORING) {
                    _restoreState.value = DonationRestoreState.FAILED
                }
                if (_purchaseState.value == DonationPurchaseState.PROCESSING) {
                    _purchaseState.value = DonationPurchaseState.FAILED
                }
            }
        })
    }

    private fun completeQueuedRestoreIfNeeded() {
        if (!restoreRequestedAfterConnect || !billingClient.isReady) return
        restoreRequestedAfterConnect = false
        _restoreState.value = DonationRestoreState.RESTORING
        refreshOwnedPurchases()
    }

    fun refresh() {
        if (!billingClient.isReady) {
            _catalogState.value = DonationCatalogState.UNAVAILABLE
            return
        }
        _catalogState.value = DonationCatalogState.LOADING
        val generation = catalogRefreshGeneration.incrementAndGet()
        val remainingQueries = AtomicInteger(2)
        val hasAnyProducts = AtomicBoolean(false)

        fun onProductQueryCompleted(
            result: BillingResult,
            list: List<ProductDetails>,
            onSuccess: (List<ProductDetails>) -> Unit,
        ) {
            if (catalogRefreshGeneration.get() != generation) return
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                onSuccess(list)
                if (list.isNotEmpty()) {
                    hasAnyProducts.set(true)
                    _catalogState.value = DonationCatalogState.AVAILABLE
                }
            }
            if (remainingQueries.decrementAndGet() == 0 && !hasAnyProducts.get()) {
                _catalogState.value = DonationCatalogState.UNAVAILABLE
            }
        }

        val subscriptionParams = DonationProducts.allSubscriptionProducts.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(subscriptionParams).build(),
        ) { result, details ->
            onProductQueryCompleted(result, details.productDetailsList) {
                _subscriptionProducts.value = it
            }
        }

        val inAppParams = DonationProducts.allInAppProducts.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(inAppParams).build(),
        ) { result, details ->
            onProductQueryCompleted(result, details.productDetailsList) {
                _products.value = it
            }
        }

        scope.launch {
            val queryResult = queryAllOwnedPurchases()
            if (queryResult.allSucceeded) {
                applyPurchases(queryResult.purchases, authoritativeSnapshot = true)
            } else if (queryResult.anySucceeded && queryResult.purchases.isNotEmpty()) {
                applyPurchases(queryResult.purchases, authoritativeSnapshot = false)
            }
        }
    }

    fun purchase(activity: Activity, product: ProductDetails) {
        if (!billingClient.isReady) {
            failureReason = "billing_not_ready"
            _purchaseState.value = DonationPurchaseState.FAILED
            return
        }
        failureReason = UNKNOWN_FAILURE
        _purchaseState.value = DonationPurchaseState.PROCESSING
        _restoreState.value = DonationRestoreState.IDLE
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(product)
            .build()
        launchBillingFlow(activity, productParams)
    }

    fun purchaseSubscription(activity: Activity, product: ProductDetails, offerToken: String) {
        if (!billingClient.isReady || offerToken.isBlank()) {
            failureReason = "billing_not_ready"
            _purchaseState.value = DonationPurchaseState.FAILED
            return
        }
        failureReason = UNKNOWN_FAILURE
        _purchaseState.value = DonationPurchaseState.PROCESSING
        _restoreState.value = DonationRestoreState.IDLE
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(product)
            .setOfferToken(offerToken)
            .build()
        launchBillingFlow(activity, productParams)
    }

    private fun launchBillingFlow(
        activity: Activity,
        productParams: BillingFlowParams.ProductDetailsParams,
    ) {
        val result = billingClient.launchBillingFlow(
            activity,
            BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(productParams)).build(),
        )
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> Unit
            BillingClient.BillingResponseCode.USER_CANCELED -> _purchaseState.value = DonationPurchaseState.IDLE
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                failureReason = ALREADY_OWNED
                _purchaseState.value = DonationPurchaseState.PROCESSING
                refreshOwnedPurchases()
            }
            else -> {
                failureReason = "billing_code_${result.responseCode}"
                _purchaseState.value = DonationPurchaseState.FAILED
            }
        }
    }

    fun reportPurchaseUnavailable() {
        failureReason = "product_unavailable"
        _purchaseState.value = DonationPurchaseState.FAILED
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> scope.launch {
                val list = purchases.orEmpty()
                val hasPendingEntitlement = list.any { purchase ->
                    purchase.purchaseState == Purchase.PurchaseState.PENDING &&
                        purchase.products.any { it in DonationProducts.allEntitledProducts }
                }
                val hasPurchasedEntitlement = list.any { purchase ->
                    purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                        purchase.products.any { it in DonationProducts.allEntitledProducts }
                }
                if (hasPendingEntitlement) {
                    _purchaseState.value = DonationPurchaseState.PENDING
                }
                val resolvedTier = applyPurchases(list, authoritativeSnapshot = false)
                if (hasPendingEntitlement) {
                    _purchaseState.value = DonationPurchaseState.PENDING
                } else if (hasPurchasedEntitlement && resolvedTier.isPremium) {
                    _purchaseState.value = DonationPurchaseState.ACTIVE
                } else {
                    _purchaseState.value = DonationPurchaseState.FAILED
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _purchaseState.value = DonationPurchaseState.IDLE
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                failureReason = ALREADY_OWNED
                _purchaseState.value = DonationPurchaseState.PROCESSING
                refreshOwnedPurchases()
            }
            else -> {
                failureReason = "billing_code_${result.responseCode}"
                _purchaseState.value = DonationPurchaseState.FAILED
            }
        }
    }

    fun restorePurchases() {
        _purchaseState.value = DonationPurchaseState.IDLE
        if (!billingClient.isReady) {
            _restoreState.value = DonationRestoreState.RESTORING
            restoreRequestedAfterConnect = true
            connectAndRefresh()
            return
        }
        _restoreState.value = DonationRestoreState.RESTORING
        refreshOwnedPurchases()
    }

    /** Persists a simulated plan tier locally and publishes it to a paired watch for debug testing. */
    suspend fun simulatePlanTierForDebug(tier: PremiumPlanTier) = reconciliationMutex.withLock {
        settingsRepository.setPremiumPlanTier(tier).first()
        _planTier.value = tier
        _ownedProductIds.value = when (tier) {
            PremiumPlanTier.SUBSCRIPTION -> setOf(DonationProducts.PLUS_SUBSCRIPTION)
            PremiumPlanTier.LIFETIME -> setOf(DonationProducts.PLUS_LIFETIME)
            PremiumPlanTier.FREE -> emptySet()
        }
        _purchaseState.value = if (tier.isPremium) DonationPurchaseState.ACTIVE else DonationPurchaseState.IDLE
        _restoreState.value = DonationRestoreState.IDLE
        _acknowledgementIssue.value = false
        publishEntitlementToWatch(tier)
    }

    /** Clears local test entitlement and publishes revocation to a paired watch. */
    suspend fun resetSimulatedDonationForDebug() = reconciliationMutex.withLock {
        settingsRepository.setPremiumPlanTier(PremiumPlanTier.FREE).first()
        _planTier.value = PremiumPlanTier.FREE
        _ownedProductIds.value = emptySet()
        _purchaseState.value = DonationPurchaseState.IDLE
        _restoreState.value = DonationRestoreState.IDLE
        _acknowledgementIssue.value = false
        publishEntitlementToWatch(PremiumPlanTier.FREE)
    }

    private fun refreshOwnedPurchases() {
        if (!billingClient.isReady) {
            if (_restoreState.value == DonationRestoreState.RESTORING) {
                _restoreState.value = DonationRestoreState.FAILED
            }
            if (_purchaseState.value == DonationPurchaseState.PROCESSING) {
                _purchaseState.value = DonationPurchaseState.FAILED
            }
            return
        }
        scope.launch {
            val queryResult = queryAllOwnedPurchases()
            if (!queryResult.anySucceeded) {
                if (_restoreState.value == DonationRestoreState.RESTORING) {
                    _restoreState.value = DonationRestoreState.FAILED
                }
                if (_purchaseState.value == DonationPurchaseState.PROCESSING) {
                    _purchaseState.value = DonationPurchaseState.FAILED
                }
                return@launch
            }
            val purchases = queryResult.purchases
            val ownedEntitledPurchase = purchases.any { purchase ->
                purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                    purchase.products.any { it in DonationProducts.allEntitledProducts }
            }
            val pendingEntitledPurchase = purchases.any { purchase ->
                purchase.purchaseState == Purchase.PurchaseState.PENDING &&
                    purchase.products.any { it in DonationProducts.allEntitledProducts }
            }
            val resolvedTier = applyPurchases(
                purchases = purchases,
                authoritativeSnapshot = queryResult.allSucceeded,
            )
            val isEntitled = resolvedTier.isPremium
            if (pendingEntitledPurchase) {
                _purchaseState.value = DonationPurchaseState.PENDING
                _restoreState.value = DonationRestoreState.IDLE
            } else if (_restoreState.value == DonationRestoreState.RESTORING) {
                _restoreState.value = when {
                    isEntitled -> DonationRestoreState.RESTORED
                    !queryResult.allSucceeded || ownedEntitledPurchase || _acknowledgementIssue.value ->
                        DonationRestoreState.FAILED
                    else -> DonationRestoreState.NO_PURCHASES
                }
            }
            if (_purchaseState.value == DonationPurchaseState.PROCESSING) {
                _purchaseState.value = when {
                    isEntitled -> DonationPurchaseState.ACTIVE
                    !queryResult.allSucceeded || ownedEntitledPurchase -> DonationPurchaseState.FAILED
                    else -> DonationPurchaseState.IDLE
                }
            }
        }
    }

    private data class CombinedPurchasesResult(
        val purchases: List<Purchase>,
        val allSucceeded: Boolean,
        val anySucceeded: Boolean,
    )

    private suspend fun queryPurchasesByType(productType: String): Pair<Boolean, List<Purchase>> =
        withTimeoutOrNull(15_000) {
            suspendCancellableCoroutine { continuation ->
                billingClient.queryPurchasesAsync(
                    QueryPurchasesParams.newBuilder().setProductType(productType).build(),
                ) { result, purchases ->
                    if (continuation.isActive) {
                        val ok = result.responseCode == BillingClient.BillingResponseCode.OK
                        continuation.resume(ok to if (ok) purchases else emptyList())
                    }
                }
            }
        } ?: (false to emptyList())

    private suspend fun queryAllOwnedPurchases(): CombinedPurchasesResult {
        val (subsOk, subsPurchases) = queryPurchasesByType(BillingClient.ProductType.SUBS)
        val (inAppOk, inAppPurchases) = queryPurchasesByType(BillingClient.ProductType.INAPP)
        return CombinedPurchasesResult(
            purchases = subsPurchases + inAppPurchases,
            allSucceeded = subsOk && inAppOk,
            anySucceeded = subsOk || inAppOk,
        )
    }

    private suspend fun applyPurchases(
        purchases: List<Purchase>,
        authoritativeSnapshot: Boolean,
    ): PremiumPlanTier =
        reconciliationMutex.withLock {
            _acknowledgementIssue.value = false
            val ownedProducts = mutableSetOf<String>()
            var acknowledgementFailed = false

            purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                .forEach { purchase ->
                    val acknowledged = purchase.isAcknowledged || acknowledgePurchase(purchase)
                    if (acknowledged) {
                        ownedProducts.addAll(purchase.products)
                    } else {
                        acknowledgementFailed = true
                    }
                }

            val pendingEntitledPurchase = purchases.any { purchase ->
                purchase.purchaseState == Purchase.PurchaseState.PENDING &&
                    purchase.products.any { it in DonationProducts.allEntitledProducts }
            }
            val existingTier = settingsRepository.getPremiumPlanTier().first()
            val acknowledgedProducts = ownedProducts
                .filter { it in DonationProducts.allEntitledProducts }
                .toSet()
            val nextOwnedProductIds = when {
                !authoritativeSnapshot -> _ownedProductIds.value + acknowledgedProducts
                pendingEntitledPurchase -> _ownedProductIds.value + acknowledgedProducts
                else -> acknowledgedProducts
            }
            _ownedProductIds.value = nextOwnedProductIds

            val ownedTier = when {
                nextOwnedProductIds.any { it in DonationProducts.allSubscriptionProducts } ->
                    PremiumPlanTier.SUBSCRIPTION
                nextOwnedProductIds.any { it in DonationProducts.allInAppProducts } ->
                    PremiumPlanTier.LIFETIME
                else -> PremiumPlanTier.FREE
            }
            val resolvedTier = when {
                ownedTier == PremiumPlanTier.SUBSCRIPTION -> PremiumPlanTier.SUBSCRIPTION
                ownedTier == PremiumPlanTier.LIFETIME -> {
                    if ((!authoritativeSnapshot || pendingEntitledPurchase) &&
                        existingTier == PremiumPlanTier.SUBSCRIPTION
                    ) {
                        PremiumPlanTier.SUBSCRIPTION
                    } else {
                        PremiumPlanTier.LIFETIME
                    }
                }
                !authoritativeSnapshot || pendingEntitledPurchase -> existingTier
                else -> PremiumPlanTier.FREE
            }

            _planTier.value = resolvedTier
            settingsRepository.setPremiumPlanTier(resolvedTier).first()
            publishEntitlementToWatch(resolvedTier)
            _acknowledgementIssue.value = acknowledgementFailed
            resolvedTier
        }

    private suspend fun acknowledgePurchase(purchase: Purchase): Boolean = withTimeoutOrNull(15_000) {
        suspendCancellableCoroutine { continuation ->
            billingClient.acknowledgePurchase(
                AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build(),
            ) { result ->
                if (continuation.isActive) {
                    continuation.resume(result.responseCode == BillingClient.BillingResponseCode.OK)
                }
            }
        }
    } ?: false

    private fun publishEntitlementToWatch(tier: PremiumPlanTier) {
        val request = PutDataMapRequest.create(DonationEntitlementContract.DATA_PATH).apply {
            dataMap.putBoolean(DonationEntitlementContract.DATA_KEY, tier.isPremium)
            dataMap.putString(DonationEntitlementContract.DATA_TIER_KEY, tier.name)
        }.asPutDataRequest().setUrgent()
        Wearable.getDataClient(appContext).putDataItem(request)
    }

    companion object {
        /** Google Play said it was bought before. */
        const val ALREADY_OWNED = "already_owned"
    }
}
