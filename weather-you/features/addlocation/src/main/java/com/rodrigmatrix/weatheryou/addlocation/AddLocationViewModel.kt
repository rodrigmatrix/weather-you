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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.City
import com.rodrigmatrix.weatheryou.domain.model.SearchAutocompleteLocation
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationSizeUseCase
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val METHOD_SEARCH = "search"
private const val METHOD_SUGGESTION = "suggestion"

class AddLocationViewModel(
    private val addLocationUseCase: AddLocationUseCase,
    private val getLocationSizeUseCase: GetLocationSizeUseCase,
    private val getFamousLocationsUseCase: GetFamousLocationsUseCase,
    private val searchLocationUseCase: SearchLocationUseCase,
    private val firebaseCrashlytics: FirebaseCrashlytics,
    private val analytics: Analytics,
    private val adsManager: AdsManager,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO,
): ViewModel<AddLocationViewState, AddLocationViewEffect>(AddLocationViewState()) {

    init {
        getFamousLocations()
    }

    fun addLocation(
        location: SearchAutocompleteLocation?,
        activity: Activity,
        showAds: Boolean = true,
    ) {
        if (location == null) return
        val isDebugApp = (activity.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        viewModelScope.launch {
            if (withContext(coroutineDispatcher) { addLocationUseCase.isSaved(location.lat, location.long) }) {
                setEffect { LocationAdded(location.lat, location.long) }
                return@launch
            }
            val reachedLimit = withContext(coroutineDispatcher) { addLocationUseCase.reachedLimit() }
            if (reachedLimit != null) {
                handleLocationLimitReached(reachedLimit)
                return@launch
            }
            setState { it.copy(isLoading = true) }
            adsManager.showRewardedInterstitial(
                activity = activity,
                showAd = !isDebugApp && showAds && (getLocationSizeUseCase().firstOrNull() ?: 0) > 1,
                flagId = "location_added_rewarded_interstitial_ad_id",
                onRewardGranted = {
                    viewModelScope.launch {
                        val savedBefore = getLocationSizeUseCase().firstOrNull()
                        addLocationUseCase(
                            name = location.name,
                            latitude = location.lat,
                            longitude = location.long,
                            countryCode = location.countryCode,
                        ).flowOn(coroutineDispatcher)
                            .onStart { setState { it.copy(isLoading = true) } }
                            .catch { exception ->
                                exception.handleError()
                            }
                            .collect {
                                logAdded(METHOD_SEARCH, savedBefore)
                                checkForReviewRequest()
                                setEffect { LocationAdded(location.lat, location.long) }
                            }
                    }
                }
            )
        }
    }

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

    fun addFamousLocation(city: City, activity: Activity, showAds: Boolean = true) {
        val isDebugApp = (activity.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        viewModelScope.launch {
            if (withContext(coroutineDispatcher) { addLocationUseCase.isSaved(city.lat, city.long) }) {
                setEffect { LocationAdded(city.lat, city.long) }
                return@launch
            }
            val reachedLimit = withContext(coroutineDispatcher) { addLocationUseCase.reachedLimit() }
            if (reachedLimit != null) {
                handleLocationLimitReached(reachedLimit)
                return@launch
            }
            setState { it.copy(isLoading = true) }
            adsManager.showRewardedInterstitial(
                activity = activity,
                showAd = !isDebugApp && showAds,
                flagId = "location_added_rewarded_interstitial_ad_id",
                onRewardGranted = {
                    viewModelScope.launch {
                        val savedBefore = getLocationSizeUseCase().firstOrNull()
                        addLocationUseCase(
                            name = activity.getString(city.name),
                            latitude = city.lat,
                            longitude = city.long,
                            countryCode = city.countryCode,
                        ).flowOn(coroutineDispatcher)
                            .onStart { setState { it.copy(isLoading = true) } }
                            .catch { exception ->
                                exception.handleError()
                            }
                            .collect {
                                logAdded(METHOD_SUGGESTION, savedBefore)
                                checkForReviewRequest()
                                setEffect { LocationAdded(city.lat, city.long) }
                            }
                    }
                }
            )
        }
    }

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
                isLoading = false,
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
                            isLoading = false,
                        )
                    }
                }
        }
    }

    /**
     * Counts from before, because reading it again here would delay [LocationAdded]. An effect is lost
     * when it arrives together with another one.
     */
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
        setState { it.copy(isLoading = false) }
    }
}
