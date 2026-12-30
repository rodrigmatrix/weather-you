package com.rodrigmatrix.weatheryou.addlocation

import android.app.Activity
import android.content.pm.ApplicationInfo
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.rodrigmatrix.weatheryou.core.viewmodel.ViewModel
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.usecase.AddLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetFamousLocationsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SearchLocationUseCase
import com.rodrigmatrix.weatheryou.addlocation.AddLocationViewEffect.LocationAdded
import com.rodrigmatrix.weatheryou.addlocation.AddLocationViewEffect.ShowError
import com.rodrigmatrix.weatheryou.ads.manager.AdsManager
import com.rodrigmatrix.weatheryou.domain.exception.LocationLimitException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.City
import com.rodrigmatrix.weatheryou.domain.model.SearchAutocompleteLocation
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationSizeUseCase
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val METHOD_SEARCH = "search"
private const val METHOD_SUGGESTION = "suggestion"

private class NewCity(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val countryCode: String,
    val method: String,
)

class AddLocationViewModel(
    private val addLocationUseCase: AddLocationUseCase,
    private val getLocationSizeUseCase: GetLocationSizeUseCase,
    private val getFamousLocationsUseCase: GetFamousLocationsUseCase,
    private val searchLocationUseCase: SearchLocationUseCase,
    private val firebaseCrashlytics: FirebaseCrashlytics,
    private val analytics: Analytics,
    private val adsManager: AdsManager,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO,
): ViewModel<AddLocationViewState, AddLocationViewEffect>(
    initialState = AddLocationViewState(),
    // The screen can be gone for a moment behind an ad, for example when the phone is turned.
    effectCapacity = Channel.BUFFERED,
) {

    /** Waits for an answer about the ad. */
    private var cityBehindAd: NewCity? = null

    /** From accepting an ad until it is over. The cities stay locked, so that a second one can not be picked. */
    private var isAdPending = false

    init {
        getFamousLocations()
    }

    fun addLocation(location: SearchAutocompleteLocation?, activity: Activity, showAds: Boolean = true) {
        if (location == null) return
        viewModelScope.launch {
            add(
                city = NewCity(location.name, location.lat, location.long, location.countryCode, METHOD_SEARCH),
                mayShowAd = showAds && !activity.isDebugApp() && (getLocationSizeUseCase().firstOrNull() ?: 0) > 1,
            )
        }
    }

    fun addFamousLocation(city: City, activity: Activity, showAds: Boolean = true) {
        val newCity = NewCity(activity.getString(city.name), city.lat, city.long, city.countryCode, METHOD_SUGGESTION)
        viewModelScope.launch { add(newCity, mayShowAd = showAds && !activity.isDebugApp()) }
    }

    private suspend fun add(city: NewCity, mayShowAd: Boolean) {
        if (withContext(coroutineDispatcher) { addLocationUseCase.isSaved(city.latitude, city.longitude) }) {
            setEffect { LocationAdded(city.latitude, city.longitude) }
            return
        }
        val reachedLimit = withContext(coroutineDispatcher) { addLocationUseCase.reachedLimit() }
        if (reachedLimit != null) {
            handleLocationLimitReached(reachedLimit)
            return
        }
        if (mayShowAd && adsManager.canShowAds()) {
            cityBehindAd = city
            setState { it.copy(adOfferCity = city.name) }
        } else {
            save(city)
        }
    }

    fun onAdAccepted(activity: Activity) {
        val city = takeCityBehindAd() ?: return
        isAdPending = true
        setState { it.copy(isLoading = true) }
        adsManager.showRewardedInterstitial(
            activity = activity,
            flagId = "location_added_rewarded_interstitial_ad_id",
            // False when the user left the screen while the ad was loading.
            isStillWanted = { viewModelScope.isActive },
            onRewardGranted = {
                isAdPending = false
                save(city)
            },
            onClosedEarly = {
                isAdPending = false
                setState { it.copy(isLoading = false) }
                setEffect { ShowError(R.string.ad_closed_early) }
            },
        )
    }

    fun onAdDeclined() {
        takeCityBehindAd()
        // Makes the cities on the screen available again.
        setState { it.copy(addAttemptFinishedTick = it.addAttemptFinishedTick + 1) }
        analytics.log(AnalyticsEvent.AD_REWARDED_DECLINED, AnalyticsParam.PLACEMENT to "add_location")
    }

    private fun takeCityBehindAd(): NewCity? {
        setState { it.copy(adOfferCity = null) }
        return cityBehindAd.also { cityBehindAd = null }
    }

    private fun save(city: NewCity) {
        // Android can close the screen behind an ad. The city is still added then, as the ad was watched.
        val scope = if (viewModelScope.isActive) viewModelScope else CoroutineScope(Dispatchers.Main)
        scope.launch {
            val savedBefore = getLocationSizeUseCase().firstOrNull()
            addLocationUseCase(
                name = city.name,
                latitude = city.latitude,
                longitude = city.longitude,
                countryCode = city.countryCode,
            ).flowOn(coroutineDispatcher)
                .onStart { setState { it.copy(isLoading = true) } }
                .catch { exception -> exception.handleError() }
                .collect {
                    logAdded(city.method, savedBefore)
                    checkForReviewRequest()
                    setEffect { LocationAdded(city.latitude, city.longitude) }
                }
        }
    }

    private fun Activity.isDebugApp() = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0

    private fun checkForReviewRequest() {
        viewModelScope.launch {
            getLocationSizeUseCase().firstOrNull()?.let {
                if (it >= 2) {
                    setEffect { AddLocationViewEffect.RequestInAppReview }
                }
            }
        }
    }

    fun onReviewRequested() = analytics.log(AnalyticsEvent.REVIEW_REQUESTED)

    private fun getFamousLocations() {
        viewModelScope.launch {
            getFamousLocationsUseCase()
                .flowOn(coroutineDispatcher)
                .catch { exception ->
                    exception.logError()
                }
                .collect { famousLocationsList ->
                    setState { it.copy(famousLocationsList = famousLocationsList) }
                }
        }
    }

    fun onQueryChanged(searchText: String) {
        setState {
            it.copy(
                searchText = searchText,
                isLoading = isAdPending,
                showKeepTyping = searchText.length < 3 && searchText.isNotEmpty(),
                showClickToSearch = searchText.length >= 3,
                showEmptyState = false,
            )
        }
    }

    fun search() {
        viewModelScope.launch {
            searchLocationUseCase(viewState.value.searchText)
                .flowOn(coroutineDispatcher)
                .onStart {
                    setState {
                        it.copy(isLoading = true)
                    }
                }
                .catch { exception ->
                    analytics.logError(AnalyticsEvent.LOCATION_SEARCH_FAILED, exception)
                    exception.logError()
                }
                .collect { locations ->
                    analytics.log(AnalyticsEvent.LOCATION_SEARCHED, AnalyticsParam.RESULT_COUNT to locations.size)
                    setState {
                        it.copy(
                            locationsList = locations,
                            showEmptyState = locations.isEmpty(),
                            showClickToSearch = false,
                            isLoading = isAdPending,
                        )
                    }
                }
        }
    }

    /** Counts from before, because reading it again here would delay [LocationAdded]. */
    private fun logAdded(method: String, savedBefore: Int?) = analytics.log(
        AnalyticsEvent.LOCATION_ADDED,
        AnalyticsParam.METHOD to method,
        AnalyticsParam.LOCATION_COUNT to savedBefore?.plus(1),
    )

    private fun handleLocationLimitReached(limit: Int) {
        analytics.log(AnalyticsEvent.LOCATION_LIMIT_REACHED, AnalyticsParam.LIMIT to limit)
        setEffect { AddLocationViewEffect.LocationLimitReached(limit) }
        setState {
            it.copy(
                isLoading = false,
                addAttemptFinishedTick = it.addAttemptFinishedTick + 1,
            )
        }
    }

    private fun Throwable.handleError() {
        if (this is LocationLimitException) {
            handleLocationLimitReached(locationLimit)
            return
        }
        firebaseCrashlytics.recordException(this)
        analytics.logError(AnalyticsEvent.LOCATION_ADD_FAILED, this)
        setEffect { ShowError(R.string.add_location_error) }
        setState { it.copy(isLoading = false) }
    }

    private fun Throwable.logError() {
        firebaseCrashlytics.recordException(this)
        setEffect { AddLocationViewEffect.ShowErrorString(this.toString()) }
        setState { it.copy(isLoading = isAdPending) }
    }
}
