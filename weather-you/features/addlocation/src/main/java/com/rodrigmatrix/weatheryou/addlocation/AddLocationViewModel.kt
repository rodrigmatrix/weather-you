package com.rodrigmatrix.weatheryou.addlocation

import android.app.Activity
import android.content.pm.ApplicationInfo
import androidx.core.os.bundleOf
import androidx.lifecycle.viewModelScope
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.rodrigmatrix.weatheryou.core.viewmodel.ViewModel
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

class AddLocationViewModel(
    private val addLocationUseCase: AddLocationUseCase,
    private val getLocationSizeUseCase: GetLocationSizeUseCase,
    private val getFamousLocationsUseCase: GetFamousLocationsUseCase,
    private val searchLocationUseCase: SearchLocationUseCase,
    private val firebaseCrashlytics: FirebaseCrashlytics,
    private val firebaseAnalytics: FirebaseAnalytics,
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
                                checkForReviewRequest()
                                firebaseAnalytics.logEvent("ADDED_LOCATION", bundleOf("name" to location.name))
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
                    firebaseAnalytics.logEvent("REQUEST_IN_APP_REVIEW", bundleOf(
                        "locations" to it
                    ))
                    setEffect { AddLocationViewEffect.RequestInAppReview }
                }
            }
        }
    }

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
                        addLocationUseCase(
                            name = activity.getString(city.name),
                            latitude = city.lat,
                            longitude = city.long,
                            countryCode = city.countryCode,
                        ).flowOn(coroutineDispatcher)
                            .onStart { setState { it.copy(isLoading = true) } }
                            .catch { exception ->
                                firebaseAnalytics.logEvent("ADD_FAMOUS_LOCATION_ERROR", bundleOf("error" to exception.localizedMessage))
                                exception.handleError()
                            }
                            .collect {
                                checkForReviewRequest()
                                firebaseAnalytics.logEvent("ADDED_FAMOUS_LOCATION", bundleOf("countryCode" to city.countryCode))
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
                    firebaseAnalytics.logEvent("ERROR_SEARCHED_LOCATION", bundleOf("error" to exception.localizedMessage))
                    exception.logError()
                }
                .collect { locations ->
                    firebaseAnalytics.logEvent("SEARCHED_LOCATION", bundleOf("name" to viewState.value.searchText))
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

    private fun handleLocationLimitReached(limit: Int) {
        firebaseAnalytics.logEvent(
            "location_limit_reached",
            bundleOf("limit" to limit),
        )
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
        firebaseAnalytics.logEvent("ADD_LOCATION_ERROR", bundleOf("error" to this.localizedMessage))
        setEffect { ShowError(R.string.add_location_error) }
        setState { it.copy(isLoading = false) }
    }

    private fun Throwable.logError() {
        firebaseCrashlytics.recordException(this)
        setEffect { AddLocationViewEffect.ShowErrorString(this.toString()) }
        setState { it.copy(isLoading = false) }
    }
}
