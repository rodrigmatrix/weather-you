package com.rodrigmatrix.weatheryou.addlocation

import android.app.Activity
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.City
import com.rodrigmatrix.weatheryou.domain.model.SearchAutocompleteLocation
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationSizeUseCase
import kotlinx.coroutines.launch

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

    private var searchJob: Job? = null

    init {
        getFamousLocations()
    }

    fun addLocation(
        location: SearchAutocompleteLocation?,
        activity: Activity,
        showAds: Boolean = true,
    ) {
        if (location == null || viewState.value.isLoading) return
        setState { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val shouldShowAd = showAds && (getLocationSizeUseCase().firstOrNull() ?: 0) > 1
                adsManager.showRewardedInterstitial(
                    activity = activity,
                    showAd = shouldShowAd,
                    flagId = "location_added_rewarded_interstitial_ad_id",
                    onRewardGranted = {
                        viewModelScope.launch {
                            addLocationUseCase(
                                location.name,
                                location.lat,
                                location.long,
                                location.countryCode,
                            ).flowOn(coroutineDispatcher)
                                .onStart { setState { it.copy(isLoading = true) } }
                                .catch { exception ->
                                    exception.handleError()
                                }
                                .collect {
                                    setState { it.copy(isLoading = false) }
                                    checkForReviewRequest()
                                    firebaseAnalytics.logEvent("ADDED_LOCATION", bundleOf("name" to location.name))
                                    setEffect { LocationAdded }
                                }
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (exception: Exception) {
                exception.handleError()
            }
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
        if (viewState.value.isLoading) return
        setState { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                adsManager.showRewardedInterstitial(
                    activity = activity,
                    showAd = showAds,
                    flagId = "location_added_rewarded_interstitial_ad_id",
                    onRewardGranted = {
                        viewModelScope.launch {
                            addLocationUseCase(
                                activity.getString(city.name),
                                city.lat,
                                city.long,
                                city.countryCode,
                            ).flowOn(coroutineDispatcher)
                                .onStart { setState { it.copy(isLoading = true) } }
                                .catch { exception ->
                                    firebaseAnalytics.logEvent("ADD_FAMOUS_LOCATION_ERROR", bundleOf("error" to exception.localizedMessage))
                                    exception.handleError()
                                }
                                .collect {
                                    setState { it.copy(isLoading = false) }
                                    checkForReviewRequest()
                                    firebaseAnalytics.logEvent("ADDED_FAMOUS_LOCATION", bundleOf("countryCode" to city.countryCode))
                                    setEffect { LocationAdded }
                                }
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (exception: Exception) {
                exception.handleError()
            }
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
        searchJob?.cancel()
        setState {
            it.copy(
                searchText = searchText,
                locationsList = emptyList(),
                isLoading = false,
                showKeepTyping = searchText.length < 3 && searchText.isNotEmpty(),
                showClickToSearch = searchText.length >= 3,
                showEmptyState = false,
            )
        }
    }

    fun search() {
        val query = viewState.value.searchText.trim()
        if (query.length < 3) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            searchLocationUseCase(query)
                .flowOn(coroutineDispatcher)
                .onStart {
                    setState {
                        it.copy(
                            locationsList = emptyList(),
                            isLoading = true,
                        )
                    }
                }
                .catch { exception ->
                    firebaseAnalytics.logEvent("ERROR_SEARCHED_LOCATION", bundleOf("error" to exception.localizedMessage))
                    exception.logError()
                }
                .collect { locations ->
                    firebaseAnalytics.logEvent("SEARCHED_LOCATION", bundleOf("name" to query))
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
    private fun Throwable.handleError() {
        firebaseCrashlytics.recordException(this)
        firebaseAnalytics.logEvent("ADD_LOCATION_ERROR", bundleOf("error" to this.localizedMessage))
        val exception = when (this) {
            is LocationLimitException -> R.string.add_location_limit_error
            else -> R.string.add_location_error
        }
        setEffect { ShowError(exception) }
        setState { it.copy(isLoading = false) }
    }

    private fun Throwable.logError() {
        firebaseCrashlytics.recordException(this)
        setEffect { AddLocationViewEffect.ShowErrorString(this.toString()) }
        setState { it.copy(isLoading = false) }
    }
}
