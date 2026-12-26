package com.rodrigmatrix.weatheryou.presentation.donation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.android.billingclient.api.ProductDetails
import com.google.firebase.analytics.FirebaseAnalytics
import com.rodrigmatrix.weatheryou.BuildConfig
import com.rodrigmatrix.weatheryou.billing.DonationBillingManager
import com.rodrigmatrix.weatheryou.billing.DonationCatalogState
import com.rodrigmatrix.weatheryou.billing.DonationProducts
import com.rodrigmatrix.weatheryou.billing.DonationPurchaseState
import com.rodrigmatrix.weatheryou.billing.DonationRestoreState
import com.rodrigmatrix.weatheryou.billing.donationBillingModule
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as DomainStrings
import com.rodrigmatrix.weatheryou.domain.model.PaywallOfferVariant
import com.rodrigmatrix.weatheryou.domain.model.PlusPlanLimits
import com.rodrigmatrix.weatheryou.domain.model.PremiumPlanTier
import com.rodrigmatrix.weatheryou.domain.repository.RemoteConfigRepository
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import com.rodrigmatrix.weatheryou.domain.usecase.GetPlusPlanLimitsUseCase
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.loadKoinModules

private const val REMOTE_CONFIG_PAYWALL_OFFER_VARIANT = "paywall_offer_variant"

private const val USER_PROP_PAYWALL_VARIANT = "paywall_variant"
private const val USER_PROP_PLAN_TIER = "plan_tier"

private const val EVENT_PAYWALL_VIEWED = "paywall_viewed"
private const val EVENT_PAYWALL_PLAN_SELECTED = "paywall_plan_selected"
private const val EVENT_PAYWALL_PURCHASE_STARTED = "paywall_purchase_started"
private const val EVENT_PAYWALL_PURCHASE_COMPLETED = "paywall_purchase_completed"
private const val EVENT_PAYWALL_PURCHASE_FAILED = "paywall_purchase_failed"
private const val EVENT_PAYWALL_RESTORE_CLICKED = "paywall_restore_clicked"

private const val PARAM_VARIANT = "variant"
private const val PARAM_CURRENT_TIER = "current_tier"
private const val PARAM_PLATFORM = "platform"
private const val PARAM_PRODUCT_ID = "product_id"
private const val PARAM_BASE_PLAN_ID = "base_plan_id"
private const val PARAM_HAS_TRIAL = "has_trial"
private const val PARAM_PLAN_TIER = "plan_tier"
private const val PARAM_REASON = "reason"
private const val PARAM_TRIGGER = "trigger"

private const val TRIGGER_ABOUT = "about"

private const val PLATFORM_ANDROID = "android"
private const val LIFETIME_BASE_PLAN_VALUE = "lifetime"

private const val DEBUG_FALLBACK_YEARLY_PRICE = "$19.99 / year"
private const val DEBUG_FALLBACK_MONTHLY_PRICE = "$2.49 / month"
private const val DEBUG_FALLBACK_LIFETIME_PRICE = "$14.99 · One-time"

private object DonationBilling : KoinComponent {
    val manager: DonationBillingManager by inject()
}

fun initializeDonationFeature() {
    loadKoinModules(donationBillingModule)
    DonationBilling.manager.connectAndRefresh()
}

private data class ResolvedSubscriptionPlan(
    val basePlanId: String,
    val offerToken: String?,
    val formattedPrice: String?,
    val hasFreeTrial: Boolean,
    val isDebugPreview: Boolean,
)

private data class PaywallBenefit(
    val icon: ImageVector,
    val title: String,
    val detail: String? = null,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DonationFeatureContent(
    triggerSource: String = TRIGGER_ABOUT,
    customHeader: (@Composable (PaywallOfferVariant) -> Unit)? = null,
    customBenefits: (@Composable (PaywallOfferVariant) -> Unit)? = null,
    billingManager: DonationBillingManager = koinInject(),
    settingsRepository: SettingsRepository = koinInject(),
    remoteConfigRepository: RemoteConfigRepository = koinInject(),
    firebaseAnalytics: FirebaseAnalytics = koinInject(),
    getPlusPlanLimitsUseCase: GetPlusPlanLimitsUseCase = koinInject(),
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val colors = WeatherYouTheme.colorScheme
    val isExpressiveLayout = WeatherYouTheme.themeSettings.enableExpressiveUi
    val planLimits = remember(getPlusPlanLimitsUseCase) { getPlusPlanLimitsUseCase() }

    val products by billingManager.products.collectAsState()
    val subscriptionProducts by billingManager.subscriptionProducts.collectAsState()
    val billingPlanTier by billingManager.planTier.collectAsState()
    val planTier by settingsRepository.getPremiumPlanTier().collectAsState(initial = billingPlanTier)
    val catalogState by billingManager.catalogState.collectAsState()
    val purchaseState by billingManager.purchaseState.collectAsState()
    val restoreState by billingManager.restoreState.collectAsState()
    val acknowledgementIssue by billingManager.acknowledgementIssue.collectAsState()

    val remoteVariant = remember(remoteConfigRepository) {
        PaywallOfferVariant.fromRemoteConfig(
            remoteConfigRepository.getString(REMOTE_CONFIG_PAYWALL_OFFER_VARIANT),
        )
    }
    var debugVariantOverride by remember { mutableStateOf<PaywallOfferVariant?>(null) }
    val activeVariant = if (BuildConfig.DEBUG) {
        debugVariantOverride ?: remoteVariant
    } else {
        remoteVariant
    }

    var selectedBasePlan by remember { mutableStateOf(DonationProducts.BASE_PLAN_YEARLY) }
    var debugBannerMessage by remember { mutableStateOf<String?>(null) }
    var previousPurchaseState by remember { mutableStateOf(purchaseState) }

    val lifecycleOwner = context.findActivity() as? LifecycleOwner

    LaunchedEffect(billingManager) { billingManager.connectAndRefresh() }
    DisposableEffect(lifecycleOwner, billingManager) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                billingManager.connectAndRefresh()
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }

    // Analytics: User properties for Firebase A/B Testing & audience segmentation
    LaunchedEffect(activeVariant, planTier) {
        firebaseAnalytics.setUserProperty(USER_PROP_PAYWALL_VARIANT, activeVariant.remoteValue)
        firebaseAnalytics.setUserProperty(USER_PROP_PLAN_TIER, planTier.name.lowercase())
    }

    // Analytics: Paywall impression when displayed for a non-premium user
    LaunchedEffect(activeVariant, planTier.isPremium, triggerSource) {
        if (!planTier.isPremium) {
            firebaseAnalytics.logEvent(
                EVENT_PAYWALL_VIEWED,
                Bundle().apply {
                    putString(PARAM_VARIANT, activeVariant.remoteValue)
                    putString(PARAM_CURRENT_TIER, planTier.name.lowercase())
                    putString(PARAM_PLATFORM, PLATFORM_ANDROID)
                    putString(PARAM_TRIGGER, triggerSource)
                },
            )
        }
    }

    // Analytics: Purchase outcome transitions
    LaunchedEffect(purchaseState) {
        val prev = previousPurchaseState
        previousPurchaseState = purchaseState
        when {
            purchaseState == DonationPurchaseState.ACTIVE && prev != DonationPurchaseState.ACTIVE -> {
                val resolvedTier = if (planTier.isPremium) planTier else billingManager.planTier.value
                firebaseAnalytics.logEvent(
                    EVENT_PAYWALL_PURCHASE_COMPLETED,
                    Bundle().apply {
                        putString(PARAM_VARIANT, activeVariant.remoteValue)
                        putString(PARAM_PLAN_TIER, resolvedTier.name.lowercase())
                        putString(PARAM_TRIGGER, triggerSource)
                    },
                )
            }
            purchaseState == DonationPurchaseState.FAILED && prev != DonationPurchaseState.FAILED -> {
                val reason = if (acknowledgementIssue) {
                    "acknowledgement_pending"
                } else {
                    "billing_failed"
                }
                firebaseAnalytics.logEvent(
                    EVENT_PAYWALL_PURCHASE_FAILED,
                    Bundle().apply {
                        putString(PARAM_VARIANT, activeVariant.remoteValue)
                        putString(PARAM_REASON, reason)
                        putString(PARAM_TRIGGER, triggerSource)
                    },
                )
            }
        }
    }

    val containerModifier = if (isExpressiveLayout) {
        Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    }

    val isPurchaseBusy = purchaseState == DonationPurchaseState.PROCESSING ||
        purchaseState == DonationPurchaseState.PENDING

    val onRestoreClick: () -> Unit = {
        debugBannerMessage = null
        firebaseAnalytics.logEvent(
            EVENT_PAYWALL_RESTORE_CLICKED,
            Bundle().apply {
                putString(PARAM_VARIANT, activeVariant.remoteValue)
                putString(PARAM_TRIGGER, triggerSource)
            },
        )
        billingManager.restorePurchases()
    }

    Box(modifier = containerModifier) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = colors.surfaceContainerLow,
            border = BorderStroke(
                width = 1.dp,
                color = if (planTier.isPremium) {
                    colors.primary.copy(alpha = 0.35f)
                } else {
                    colors.outlineVariant.copy(alpha = 0.5f)
                },
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.primaryContainer.copy(
                                    alpha = if (planTier.isPremium) 0.62f else 0.44f,
                                ),
                                colors.surfaceContainerLow,
                            ),
                        ),
                    )
                    .padding(20.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (planTier.isPremium) {
                        ActiveMemberHeroContent(
                            planTier = planTier,
                            planLimits = planLimits,
                            onManageSubscription = {
                                val manageUri = Uri.parse(
                                    "https://play.google.com/store/account/subscriptions" +
                                        "?sku=${DonationProducts.PLUS_SUBSCRIPTION}" +
                                        "&package=${context.packageName}",
                                )
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, manageUri))
                                }
                            },
                        )
                    } else {
                        when (activeVariant) {
                            PaywallOfferVariant.SUBSCRIPTION -> {
                                val subscriptionProduct = subscriptionProducts.firstOrNull {
                                    it.productId == DonationProducts.PLUS_SUBSCRIPTION
                                }
                                SubscriptionPaywallContent(
                                    subscriptionProduct = subscriptionProduct,
                                    catalogState = catalogState,
                                    selectedBasePlan = selectedBasePlan,
                                    isPurchaseBusy = isPurchaseBusy,
                                    planLimits = planLimits,
                                    customHeader = customHeader,
                                    customBenefits = customBenefits,
                                    onSelectPlan = { basePlanId, hasTrial ->
                                        if (selectedBasePlan != basePlanId) {
                                            selectedBasePlan = basePlanId
                                            firebaseAnalytics.logEvent(
                                                EVENT_PAYWALL_PLAN_SELECTED,
                                                Bundle().apply {
                                                    putString(PARAM_VARIANT, activeVariant.remoteValue)
                                                    putString(PARAM_PRODUCT_ID, DonationProducts.PLUS_SUBSCRIPTION)
                                                    putString(PARAM_BASE_PLAN_ID, basePlanId)
                                                    putString(PARAM_HAS_TRIAL, hasTrial.toString())
                                                    putString(PARAM_TRIGGER, triggerSource)
                                                },
                                            )
                                        }
                                    },
                                    onRetryCatalog = { billingManager.connectAndRefresh() },
                                    onStartPurchase = { resolvedPlan ->
                                        debugBannerMessage = null
                                        firebaseAnalytics.logEvent(
                                            EVENT_PAYWALL_PURCHASE_STARTED,
                                            Bundle().apply {
                                                putString(PARAM_VARIANT, activeVariant.remoteValue)
                                                putString(PARAM_PRODUCT_ID, DonationProducts.PLUS_SUBSCRIPTION)
                                                putString(PARAM_BASE_PLAN_ID, resolvedPlan.basePlanId)
                                                putString(PARAM_TRIGGER, triggerSource)
                                            },
                                        )
                                        if (subscriptionProduct != null && !resolvedPlan.offerToken.isNullOrBlank()) {
                                            context.findActivity()?.let { activity ->
                                                billingManager.purchaseSubscription(
                                                    activity = activity,
                                                    product = subscriptionProduct,
                                                    offerToken = resolvedPlan.offerToken,
                                                )
                                            } ?: billingManager.reportPurchaseUnavailable()
                                        } else if (BuildConfig.DEBUG && resolvedPlan.isDebugPreview) {
                                            coroutineScope.launch {
                                                billingManager.simulatePlanTierForDebug(PremiumPlanTier.SUBSCRIPTION)
                                            }
                                            val message = "Debug preview: WeatherYou Plus Subscription activated"
                                            debugBannerMessage = message
                                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                        } else {
                                            billingManager.reportPurchaseUnavailable()
                                        }
                                    },
                                )
                            }

                            PaywallOfferVariant.ONE_TIME -> {
                                val lifetimeProduct = products.firstOrNull {
                                    it.productId == DonationProducts.PLUS_LIFETIME
                                }
                                LifetimePaywallContent(
                                    lifetimeProduct = lifetimeProduct,
                                    catalogState = catalogState,
                                    isPurchaseBusy = isPurchaseBusy,
                                    planLimits = planLimits,
                                    customHeader = customHeader,
                                    customBenefits = customBenefits,
                                    onRetryCatalog = { billingManager.connectAndRefresh() },
                                    onStartPurchase = { isDebugPreview ->
                                        debugBannerMessage = null
                                        firebaseAnalytics.logEvent(
                                            EVENT_PAYWALL_PURCHASE_STARTED,
                                            Bundle().apply {
                                                putString(PARAM_VARIANT, activeVariant.remoteValue)
                                                putString(PARAM_PRODUCT_ID, DonationProducts.PLUS_LIFETIME)
                                                putString(PARAM_BASE_PLAN_ID, LIFETIME_BASE_PLAN_VALUE)
                                                putString(PARAM_TRIGGER, triggerSource)
                                            },
                                        )
                                        if (lifetimeProduct != null) {
                                            context.findActivity()?.let { activity ->
                                                billingManager.purchase(activity, lifetimeProduct)
                                            } ?: billingManager.reportPurchaseUnavailable()
                                        } else if (BuildConfig.DEBUG && isDebugPreview) {
                                            coroutineScope.launch {
                                                billingManager.simulatePlanTierForDebug(PremiumPlanTier.LIFETIME)
                                            }
                                            val message = "Debug preview: WeatherYou Plus Lifetime activated"
                                            debugBannerMessage = message
                                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                        } else {
                                            billingManager.reportPurchaseUnavailable()
                                        }
                                    },
                                )
                            }
                        }
                    }

                    // Inline status & feedback banners (zero dead ends)
                    PaywallPurchaseStatusBanner(
                        state = purchaseState,
                        acknowledgementIssue = acknowledgementIssue,
                    )
                    PaywallRestoreStatusBanner(
                        state = restoreState,
                        acknowledgementIssue = acknowledgementIssue,
                    )
                    debugBannerMessage?.let { message ->
                        if (BuildConfig.DEBUG) {
                            PaywallInlineNotice(
                                icon = Icons.Rounded.BugReport,
                                message = message,
                                containerColor = colors.tertiaryContainer,
                                contentColor = colors.onTertiaryContainer,
                            )
                        }
                    }

                    // Restore Purchases action
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        TextButton(
                            onClick = onRestoreClick,
                            enabled = restoreState != DonationRestoreState.RESTORING,
                        ) {
                            Text(
                                text = stringResource(DomainStrings.string.plus_restore_purchases),
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                        }
                    }

                    // Debug-only A/B & Tier preview controls
                    if (BuildConfig.DEBUG) {
                        DebugAbPreviewBar(
                            remoteVariant = remoteVariant,
                            activeVariant = activeVariant,
                            planTier = planTier,
                            onSelectVariant = { variant ->
                                debugBannerMessage = null
                                debugVariantOverride = variant
                            },
                            onSelectTier = { tier ->
                                debugBannerMessage = null
                                coroutineScope.launch {
                                    billingManager.simulatePlanTierForDebug(tier)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveMemberHeroContent(
    planTier: PremiumPlanTier,
    planLimits: PlusPlanLimits,
    onManageSubscription: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val isSubscription = planTier == PremiumPlanTier.SUBSCRIPTION
    val locationLimit = if (isSubscription) planLimits.subscription else planLimits.lifetime

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = colors.primary,
            contentColor = colors.onPrimary,
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(
                        if (isSubscription) {
                            DomainStrings.string.plus_active_sub_title
                        } else {
                            DomainStrings.string.plus_active_lifetime_title
                        },
                    ),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 25.sp,
                    letterSpacing = (-0.3).sp,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Surface(
                    shape = CircleShape,
                    color = colors.primary,
                    contentColor = colors.onPrimary,
                ) {
                    Text(
                        text = stringResource(DomainStrings.string.plus_active_badge),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = stringResource(
                    if (isSubscription) {
                        DomainStrings.string.plus_active_sub_subtitle
                    } else {
                        DomainStrings.string.plus_active_lifetime_subtitle
                    },
                    locationLimit,
                ),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.onPrimaryContainer.copy(alpha = 0.85f),
            )
        }
    }

    PaywallBenefitList(
        benefits = listOf(
            PaywallBenefit(
                icon = Icons.Rounded.LocationOn,
                title = stringResource(
                    if (isSubscription) {
                        DomainStrings.string.plus_benefit_locations_sub
                    } else {
                        DomainStrings.string.plus_benefit_locations_lifetime
                    },
                    locationLimit,
                ),
            ),
            PaywallBenefit(
                icon = if (isSubscription) Icons.Rounded.Block else Icons.Rounded.Verified,
                title = stringResource(
                    if (isSubscription) {
                        DomainStrings.string.plus_benefit_ad_free
                    } else {
                        DomainStrings.string.plus_benefit_ad_free_forever
                    },
                ),
            ),
            PaywallBenefit(
                icon = Icons.Rounded.Devices,
                title = stringResource(DomainStrings.string.plus_benefit_multi_device),
            ),
            PaywallBenefit(
                icon = Icons.Rounded.Watch,
                title = stringResource(DomainStrings.string.plus_benefit_wear_os),
            ),
        ),
    )

    if (isSubscription) {
        FilledTonalButton(
            onClick = onManageSubscription,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(
                text = stringResource(DomainStrings.string.plus_manage_subscription),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun SubscriptionPaywallContent(
    subscriptionProduct: ProductDetails?,
    catalogState: DonationCatalogState,
    selectedBasePlan: String,
    isPurchaseBusy: Boolean,
    planLimits: PlusPlanLimits,
    customHeader: (@Composable (PaywallOfferVariant) -> Unit)?,
    customBenefits: (@Composable (PaywallOfferVariant) -> Unit)?,
    onSelectPlan: (basePlanId: String, hasTrial: Boolean) -> Unit,
    onRetryCatalog: () -> Unit,
    onStartPurchase: (ResolvedSubscriptionPlan) -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val yearlyPriceFormat = stringResource(DomainStrings.string.plus_plan_yearly_price_format)
    val monthlyPriceFormat = stringResource(DomainStrings.string.plus_plan_monthly_price_format)

    val yearlyPlan = remember(subscriptionProduct, yearlyPriceFormat) {
        resolveSubscriptionPlan(
            product = subscriptionProduct,
            basePlanId = DonationProducts.BASE_PLAN_YEARLY,
            preferFreeTrial = true,
            priceFormat = yearlyPriceFormat,
            debugFallbackPrice = DEBUG_FALLBACK_YEARLY_PRICE,
            debugFallbackTrial = true,
        )
    }
    val monthlyPlan = remember(subscriptionProduct, monthlyPriceFormat) {
        resolveSubscriptionPlan(
            product = subscriptionProduct,
            basePlanId = DonationProducts.BASE_PLAN_MONTHLY,
            preferFreeTrial = false,
            priceFormat = monthlyPriceFormat,
            debugFallbackPrice = DEBUG_FALLBACK_MONTHLY_PRICE,
            debugFallbackTrial = false,
        )
    }

    val effectiveSelectedBasePlan = when {
        selectedBasePlan == DonationProducts.BASE_PLAN_YEARLY &&
            yearlyPlan.formattedPrice == null &&
            monthlyPlan.formattedPrice != null -> DonationProducts.BASE_PLAN_MONTHLY
        selectedBasePlan == DonationProducts.BASE_PLAN_MONTHLY &&
            monthlyPlan.formattedPrice == null &&
            yearlyPlan.formattedPrice != null -> DonationProducts.BASE_PLAN_YEARLY
        else -> selectedBasePlan
    }
    val activePlan = if (effectiveSelectedBasePlan == DonationProducts.BASE_PLAN_MONTHLY) {
        monthlyPlan
    } else {
        yearlyPlan
    }
    val hasLiveOffers = (yearlyPlan.formattedPrice != null && !yearlyPlan.isDebugPreview) ||
        (monthlyPlan.formattedPrice != null && !monthlyPlan.isDebugPreview)
    val canShowPlans = hasLiveOffers || (BuildConfig.DEBUG && catalogState != DonationCatalogState.LOADING)

    if (customHeader != null) {
        customHeader(PaywallOfferVariant.SUBSCRIPTION)
    } else {
        PaywallHeader(
            title = stringResource(DomainStrings.string.plus_paywall_sub_title),
            subtitle = stringResource(DomainStrings.string.plus_paywall_sub_subtitle),
        )
    }

    if (customBenefits != null) {
        customBenefits(PaywallOfferVariant.SUBSCRIPTION)
    } else {
        PaywallBenefitList(
            benefits = listOf(
                PaywallBenefit(
                    icon = Icons.Rounded.LocationOn,
                    title = stringResource(
                        DomainStrings.string.plus_benefit_locations_sub,
                        planLimits.subscription,
                    ),
                    detail = stringResource(
                        DomainStrings.string.plus_benefit_locations_free_compare,
                        planLimits.free,
                    ),
                ),
                PaywallBenefit(
                    icon = Icons.Rounded.Block,
                    title = stringResource(DomainStrings.string.plus_benefit_ad_free),
                ),
                PaywallBenefit(
                    icon = Icons.Rounded.Devices,
                    title = stringResource(DomainStrings.string.plus_benefit_multi_device),
                ),
                PaywallBenefit(
                    icon = Icons.Rounded.Watch,
                    title = stringResource(DomainStrings.string.plus_benefit_wear_os),
                ),
            ),
        )
    }

    when {
        catalogState == DonationCatalogState.LOADING && !hasLiveOffers -> {
            PaywallLoadingRow(message = stringResource(DomainStrings.string.plus_loading_plans))
        }

        !canShowPlans -> {
            PaywallCatalogUnavailable(onRetry = onRetryCatalog)
        }

        else -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                yearlyPlan.formattedPrice?.let { price ->
                    SubscriptionPlanOptionTile(
                        title = stringResource(DomainStrings.string.plus_plan_yearly),
                        priceLabel = price,
                        caption = stringResource(
                            if (yearlyPlan.hasFreeTrial) {
                                DomainStrings.string.plus_plan_yearly_trial_caption
                            } else {
                                DomainStrings.string.plus_plan_yearly_caption
                            },
                        ),
                        badgeText = stringResource(
                            if (yearlyPlan.hasFreeTrial) {
                                DomainStrings.string.plus_plan_badge_best_value_trial
                            } else {
                                DomainStrings.string.plus_plan_badge_best_value
                            },
                        ),
                        selected = effectiveSelectedBasePlan == DonationProducts.BASE_PLAN_YEARLY,
                        onClick = {
                            onSelectPlan(DonationProducts.BASE_PLAN_YEARLY, yearlyPlan.hasFreeTrial)
                        },
                    )
                }

                monthlyPlan.formattedPrice?.let { price ->
                    SubscriptionPlanOptionTile(
                        title = stringResource(DomainStrings.string.plus_plan_monthly),
                        priceLabel = price,
                        caption = stringResource(DomainStrings.string.plus_plan_monthly_caption),
                        badgeText = null,
                        selected = effectiveSelectedBasePlan == DonationProducts.BASE_PLAN_MONTHLY,
                        onClick = {
                            onSelectPlan(DonationProducts.BASE_PLAN_MONTHLY, monthlyPlan.hasFreeTrial)
                        },
                    )
                }
            }

            val ctaLabel = if (
                effectiveSelectedBasePlan == DonationProducts.BASE_PLAN_YEARLY && yearlyPlan.hasFreeTrial
            ) {
                stringResource(DomainStrings.string.plus_cta_start_trial)
            } else {
                stringResource(DomainStrings.string.plus_cta_subscribe)
            }

            PaywallPrimaryCtaButton(
                label = ctaLabel,
                enabled = !isPurchaseBusy && activePlan.formattedPrice != null,
                onClick = { onStartPurchase(activePlan) },
            )

            Text(
                text = stringResource(DomainStrings.string.plus_renewal_disclosure),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LifetimePaywallContent(
    lifetimeProduct: ProductDetails?,
    catalogState: DonationCatalogState,
    isPurchaseBusy: Boolean,
    planLimits: PlusPlanLimits,
    customHeader: (@Composable (PaywallOfferVariant) -> Unit)?,
    customBenefits: (@Composable (PaywallOfferVariant) -> Unit)?,
    onRetryCatalog: () -> Unit,
    onStartPurchase: (isDebugPreview: Boolean) -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val livePrice = lifetimeProduct?.oneTimePurchaseOfferDetails?.formattedPrice
    val isDebugPreview = BuildConfig.DEBUG && livePrice == null &&
        catalogState != DonationCatalogState.LOADING
    val displayPrice = livePrice ?: if (isDebugPreview) DEBUG_FALLBACK_LIFETIME_PRICE else null

    if (customHeader != null) {
        customHeader(PaywallOfferVariant.ONE_TIME)
    } else {
        PaywallHeader(
            title = stringResource(DomainStrings.string.plus_paywall_lifetime_title),
            subtitle = stringResource(DomainStrings.string.plus_paywall_lifetime_subtitle),
        )
    }

    if (customBenefits != null) {
        customBenefits(PaywallOfferVariant.ONE_TIME)
    } else {
        PaywallBenefitList(
            benefits = listOf(
                PaywallBenefit(
                    icon = Icons.Rounded.LocationOn,
                    title = stringResource(
                        DomainStrings.string.plus_benefit_locations_lifetime,
                        planLimits.lifetime,
                    ),
                    detail = stringResource(
                        DomainStrings.string.plus_benefit_locations_free_compare,
                        planLimits.free,
                    ),
                ),
                PaywallBenefit(
                    icon = Icons.Rounded.Verified,
                    title = stringResource(DomainStrings.string.plus_benefit_ad_free_forever),
                ),
                PaywallBenefit(
                    icon = Icons.Rounded.Devices,
                    title = stringResource(DomainStrings.string.plus_benefit_multi_device),
                ),
                PaywallBenefit(
                    icon = Icons.Rounded.Watch,
                    title = stringResource(DomainStrings.string.plus_benefit_wear_os),
                ),
            ),
        )
    }

    when {
        catalogState == DonationCatalogState.LOADING && livePrice == null -> {
            PaywallLoadingRow(message = stringResource(DomainStrings.string.plus_loading_plans))
        }

        displayPrice == null -> {
            PaywallCatalogUnavailable(onRetry = onRetryCatalog)
        }

        else -> {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(2.dp, colors.primary),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primary,
                        contentColor = colors.onPrimary,
                    ) {
                        Text(
                            text = stringResource(DomainStrings.string.plus_plan_lifetime_badge),
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(DomainStrings.string.plus_plan_lifetime_label),
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                color = colors.onSurface,
                            )
                            Text(
                                text = stringResource(DomainStrings.string.plus_plan_lifetime_caption),
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = colors.onPrimaryContainer.copy(alpha = 0.85f),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = displayPrice,
                            style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                lineHeight = 22.sp,
                            ),
                            color = colors.onSurface,
                        )
                    }
                }
            }

            PaywallPrimaryCtaButton(
                label = stringResource(DomainStrings.string.plus_cta_unlock_forever),
                enabled = !isPurchaseBusy,
                onClick = { onStartPurchase(isDebugPreview) },
            )

            Text(
                text = stringResource(DomainStrings.string.plus_lifetime_disclosure),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PaywallHeader(
    title: String,
    subtitle: String,
) {
    val colors = WeatherYouTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = colors.primary,
            contentColor = colors.onPrimary,
            modifier = Modifier.size(46.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.3).sp,
                color = colors.onSurface,
            )
            Text(
                text = subtitle,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PaywallBenefitList(
    benefits: List<PaywallBenefit>,
) {
    val colors = WeatherYouTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        benefits.forEach { benefit ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    modifier = Modifier.size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = benefit.icon,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = benefit.title,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = colors.onSurface,
                    )
                    benefit.detail?.let { detail ->
                        Text(
                            text = "($detail)",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SubscriptionPlanOptionTile(
    title: String,
    priceLabel: String,
    caption: String,
    badgeText: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "planTileScale",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            colors.primaryContainer.copy(alpha = 0.55f)
        } else {
            colors.surfaceContainerHigh
        },
        label = "planTileContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            colors.primary
        } else {
            colors.outlineVariant.copy(alpha = 0.65f)
        },
        label = "planTileBorder",
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                this.selected = selected
                this.role = Role.RadioButton
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (badgeText != null) {
                Surface(
                    shape = CircleShape,
                    color = colors.primary,
                    contentColor = colors.onPrimary,
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = if (selected) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.RadioButtonUnchecked
                    },
                    contentDescription = null,
                    tint = if (selected) colors.primary else colors.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = colors.onSurface,
                    )
                    Text(
                        text = caption,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = if (selected) {
                            colors.onPrimaryContainer.copy(alpha = 0.85f)
                        } else {
                            colors.onSurfaceVariant
                        },
                    )
                }

                Text(
                    text = priceLabel,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                    ),
                    color = colors.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PaywallPrimaryCtaButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "paywallCtaScale",
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PaywallCatalogUnavailable(
    onRetry: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PaywallInlineNotice(
            icon = Icons.Rounded.ErrorOutline,
            message = stringResource(DomainStrings.string.plus_plans_unavailable),
            containerColor = colors.errorContainer,
            contentColor = colors.onErrorContainer,
        )
        FilledTonalButton(
            onClick = onRetry,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(DomainStrings.string.plus_retry),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun PaywallLoadingRow(message: String) {
    val colors = WeatherYouTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator(
            strokeWidth = 2.5.dp,
            color = colors.primary,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = message,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun PaywallPurchaseStatusBanner(
    state: DonationPurchaseState,
    acknowledgementIssue: Boolean,
) {
    val colors = WeatherYouTheme.colorScheme
    when {
        state == DonationPurchaseState.PROCESSING -> {
            PaywallLoadingRow(message = stringResource(DomainStrings.string.plus_status_processing))
        }
        state == DonationPurchaseState.PENDING -> {
            PaywallInlineNotice(
                icon = Icons.Rounded.Schedule,
                message = stringResource(DomainStrings.string.plus_status_pending),
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            )
        }
        state == DonationPurchaseState.FAILED && acknowledgementIssue -> {
            PaywallInlineNotice(
                icon = Icons.Rounded.ErrorOutline,
                message = stringResource(DomainStrings.string.plus_status_acknowledgement_pending),
                containerColor = colors.errorContainer,
                contentColor = colors.onErrorContainer,
            )
        }
        state == DonationPurchaseState.FAILED -> {
            PaywallInlineNotice(
                icon = Icons.Rounded.ErrorOutline,
                message = stringResource(DomainStrings.string.plus_status_failed),
                containerColor = colors.errorContainer,
                contentColor = colors.onErrorContainer,
            )
        }
    }
}

@Composable
private fun PaywallRestoreStatusBanner(
    state: DonationRestoreState,
    acknowledgementIssue: Boolean,
) {
    val colors = WeatherYouTheme.colorScheme
    when {
        state == DonationRestoreState.RESTORING -> {
            PaywallLoadingRow(message = stringResource(DomainStrings.string.plus_status_restoring))
        }
        state == DonationRestoreState.RESTORED -> {
            PaywallInlineNotice(
                icon = Icons.Rounded.CheckCircle,
                message = stringResource(DomainStrings.string.plus_status_restored),
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
            )
        }
        state == DonationRestoreState.NO_PURCHASES -> {
            PaywallInlineNotice(
                icon = Icons.Rounded.Info,
                message = stringResource(DomainStrings.string.plus_status_restore_empty),
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            )
        }
        state == DonationRestoreState.FAILED && !acknowledgementIssue -> {
            PaywallInlineNotice(
                icon = Icons.Rounded.ErrorOutline,
                message = stringResource(DomainStrings.string.plus_status_restore_failed),
                containerColor = colors.errorContainer,
                contentColor = colors.onErrorContainer,
            )
        }
    }
}

@Composable
private fun PaywallInlineNotice(
    icon: ImageVector,
    message: String,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = contentColor,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DebugAbPreviewBar(
    remoteVariant: PaywallOfferVariant,
    activeVariant: PaywallOfferVariant,
    planTier: PremiumPlanTier,
    onSelectVariant: (PaywallOfferVariant) -> Unit,
    onSelectTier: (PremiumPlanTier) -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.BugReport,
                    contentDescription = null,
                    tint = colors.tertiary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Debug A/B Preview",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = colors.onSurface,
                )
            }
            Text(
                text = "RC: ${remoteVariant.remoteValue}",
                style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 11.sp),
                color = colors.onSurfaceVariant,
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DebugPreviewPill(
                label = "Sub Arm",
                selected = activeVariant == PaywallOfferVariant.SUBSCRIPTION,
                onClick = { onSelectVariant(PaywallOfferVariant.SUBSCRIPTION) },
            )
            DebugPreviewPill(
                label = "One-Time Arm",
                selected = activeVariant == PaywallOfferVariant.ONE_TIME,
                onClick = { onSelectVariant(PaywallOfferVariant.ONE_TIME) },
            )
            DebugPreviewPill(
                label = "Free",
                selected = planTier == PremiumPlanTier.FREE,
                onClick = { onSelectTier(PremiumPlanTier.FREE) },
            )
            DebugPreviewPill(
                label = "Sub (20)",
                selected = planTier == PremiumPlanTier.SUBSCRIPTION,
                onClick = { onSelectTier(PremiumPlanTier.SUBSCRIPTION) },
            )
            DebugPreviewPill(
                label = "Lifetime (10)",
                selected = planTier == PremiumPlanTier.LIFETIME,
                onClick = { onSelectTier(PremiumPlanTier.LIFETIME) },
            )
        }
    }
}

@Composable
private fun DebugPreviewPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.tertiaryContainer else colors.surfaceContainerHigh,
        contentColor = if (selected) colors.onTertiaryContainer else colors.onSurfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) colors.tertiary else colors.outlineVariant.copy(alpha = 0.6f),
        ),
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.SansSerif,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            modifier = Modifier.padding(
                PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            ),
        )
    }
}

private fun resolveSubscriptionPlan(
    product: ProductDetails?,
    basePlanId: String,
    preferFreeTrial: Boolean,
    priceFormat: String,
    debugFallbackPrice: String,
    debugFallbackTrial: Boolean,
): ResolvedSubscriptionPlan {
    val matchingOffers = product?.subscriptionOfferDetails
        .orEmpty()
        .filter { it.basePlanId == basePlanId }

    if (matchingOffers.isNotEmpty()) {
        val preferredOffer = if (preferFreeTrial) {
            matchingOffers.firstOrNull { it.offerId == DonationProducts.OFFER_TRIAL_7D }
                ?: matchingOffers.firstOrNull { offer ->
                    offer.pricingPhases.pricingPhaseList.any { it.priceAmountMicros == 0L }
                }
                ?: matchingOffers.first()
        } else {
            matchingOffers.firstOrNull { it.offerId == null } ?: matchingOffers.first()
        }

        val phases = preferredOffer.pricingPhases.pricingPhaseList
        val hasFreeTrial = phases.any { it.priceAmountMicros == 0L }
        val recurringPrice = phases.lastOrNull { it.priceAmountMicros > 0L }?.formattedPrice
            ?: phases.lastOrNull()?.formattedPrice
        val formattedPrice = recurringPrice?.let { String.format(priceFormat, it) }

        return ResolvedSubscriptionPlan(
            basePlanId = basePlanId,
            offerToken = preferredOffer.offerToken,
            formattedPrice = formattedPrice,
            hasFreeTrial = hasFreeTrial,
            isDebugPreview = false,
        )
    }

    return if (BuildConfig.DEBUG) {
        ResolvedSubscriptionPlan(
            basePlanId = basePlanId,
            offerToken = null,
            formattedPrice = debugFallbackPrice,
            hasFreeTrial = debugFallbackTrial,
            isDebugPreview = true,
        )
    } else {
        ResolvedSubscriptionPlan(
            basePlanId = basePlanId,
            offerToken = null,
            formattedPrice = null,
            hasFreeTrial = false,
            isDebugPreview = false,
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
