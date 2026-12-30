package com.rodrigmatrix.weatheryou.home.presentation.home

import androidx.core.os.bundleOf
import androidx.lifecycle.viewModelScope
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import com.rodrigmatrix.weatheryou.core.viewmodel.ViewModel
import com.rodrigmatrix.weatheryou.data.local.UserLocationDataSource
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.usecase.DeleteLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.UpdateLocationsUseCase
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationByLatLongUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.UpdateLocationsListOrderUseCase
import com.rodrigmatrix.weatheryou.home.presentation.home.HomeViewEffect.Error
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.collections.firstOrNull

private const val FIVE_MINUTES_MILLI = 300000L

private val ADDED_LOCATION_TIMEOUT = 10.seconds

/** Longer, because the place can be the last one of the list to get its weather. */
private val ALERT_LOCATION_TIMEOUT = 30.seconds

class HomeViewModel(
    private val updateLocationsUseCase: UpdateLocationsUseCase,
    private val getLocationsUseCase: GetLocationsUseCase,
    private val deleteLocationUseCase: DeleteLocationUseCase,
    private val getAppSettingsUseCase: GetAppSettingsUseCase,
    private val getLocationByLatLongUseCase: GetLocationByLatLongUseCase,
    private val updateLocationsListOrderUseCase: UpdateLocationsListOrderUseCase,
    private val firebaseAnalytics: FirebaseAnalytics,
    private val userLocationDataSource: UserLocationDataSource,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO,
): ViewModel<HomeUiState, HomeViewEffect>(HomeUiState()) {

    private var updateCount = 0

    private var updateLocationsJob: Job? = null

    /** Finds a place to show that is not in the list yet. */
    private var pendingLocation: ((WeatherLocation) -> Boolean)? = null

    init {
        loadLocations()
        updateLocations(forceUpdate = false)
        viewModelScope.launch {
            getAppSettingsUseCase()
                .collect { settings ->
                    setState {
                        it.copy(
                            enableWeatherAnimations = settings.enableWeatherAnimations,
                            enableThemeColorWithWeatherAnimations = settings.enableThemeColorWithWeatherAnimations,
                        )
                    }
                }
        }
    }

    fun loadLocations() {
        viewModelScope.launch {
            getLocationsUseCase()
                .flowOn(coroutineDispatcher)
                .onStart { setState { it.copy(isLoading = true) } }
                .collect { weatherLocationsList ->
                    firebaseAnalytics.logEvent("LOADED_LOCATIONS",
                        bundleOf(
                            "size" to weatherLocationsList.size,
                            "names" to weatherLocationsList.joinToString(separator = ",") { it.name },
                        )
                    )
                    setState {
                        if (weatherLocationsList.size >= 2) {
                            setEffect { HomeViewEffect.ShowInAppReview }
                        }
                        it.copy(
                            locationsList = weatherLocationsList,
                            selectedWeatherLocation = getSelectedWeatherLocation(weatherLocationsList),
                            isLoading = false,
                        )
                    }
                    openPendingLocationIfLoaded()
                }
        }
    }

    fun updateLocations() {
        updateLocations(forceUpdate = true)
    }

    fun updateLocations(forceUpdate: Boolean) {
        updateLocationsJob?.cancel()
        updateCount = 0
        updateLocationsJob = viewModelScope.launch {
            while (updateCount < 5) {
                val shouldForce = forceUpdate && updateCount == 0
                updateCount++
                val startTime = System.currentTimeMillis()
                setState { it.copy(isRefreshingLocations = true) }
                val minDisplayDurationMs = if (shouldForce) 1350L else 550L
                updateLocationsUseCase(forceUpdate = shouldForce)
                    .flowOn(coroutineDispatcher)
                    .catch {
                        firebaseAnalytics.logEvent("UPDATE_LOCATIONS_ERROR", bundleOf("error" to it.localizedMessage))
                        val elapsed = System.currentTimeMillis() - startTime
                        if (elapsed < minDisplayDurationMs) delay(minDisplayDurationMs - elapsed)
                        setState {
                            it.copy(
                                isRefreshingLocations = false,
                                isLoading = false,
                            )
                        }
                    }
                    .firstOrNull().let {
                        firebaseAnalytics.logEvent("UPDATED_LOCATIONS", bundleOf())
                        val elapsed = System.currentTimeMillis() - startTime
                        if (elapsed < minDisplayDurationMs) delay(minDisplayDurationMs - elapsed)
                        setState {
                            it.copy(
                                isLoading = false,
                                isRefreshingLocations = false,
                            )
                        }
                        setEffect { HomeViewEffect.UpdateWidgets }
                    }
                delay(FIVE_MINUTES_MILLI)
            }
        }
    }

    fun onLocationPermissionGranted() {
        viewModelScope.launch {
            setState { it.copy(isRefreshingLocations = true, isLoading = true) }
            updateLocations()
        }
    }

    private fun getSelectedWeatherLocation(locationsList: List<WeatherLocation>): WeatherLocation? {
        val selected = viewState.value.selectedWeatherLocation ?: return null
        // Two places can share a name, like the current location and the same city saved by hand.
        return locationsList.find { it.id == selected.id && it.isCurrentLocation == selected.isCurrentLocation }
            ?: locationsList.find { it.name == selected.name }
    }

    fun onDialogStateChanged(dialogState: HomeDialogState) {
        setState { it.copy(dialogState = dialogState) }
    }

    fun deleteLocation() {
        viewState.value.selectedWeatherLocation?.let {
            deleteLocation(it)
        }
    }

    fun orderLocations(list: List<WeatherLocation>) {
        viewModelScope.launch {
            updateLocationsListOrderUseCase(list)
                .flowOn(coroutineDispatcher)
                .catch { it.handleError() }
                .collect()
        }
    }

    fun deleteLocation(location: WeatherLocation) {
        viewModelScope.launch {
            onDialogStateChanged(HomeDialogState.Hidden)
            deleteLocationUseCase(location)
                .flowOn(coroutineDispatcher)
                .onStart { setState { it.copy(isLoading = true) } }
                .onCompletion { setState { it.copy(isLoading = false) } }
                .catch { exception ->
                    exception.handleError()
                }
                .collect {
                    setState {
                        it.copy(
                            isLoading = false,
                            selectedWeatherLocation = null,
                        )
                    }
                }
        }
    }

    fun selectLocation(weatherLocation: WeatherLocation? = null) {
        setState {
            it.copy(selectedWeatherLocation = weatherLocation)
        }
    }

    /** Shows a city that was just added, as soon as its weather is in the list. */
    fun openAddedLocation(latitude: Double, longitude: Double) {
        openWhenLoaded(ADDED_LOCATION_TIMEOUT) { !it.isCurrentLocation && it.latitude == latitude && it.longitude == longitude }
    }

    /** Shows the place an alert notification is about, with new weather so the alert is there too. */
    fun openAlertLocation(id: Int) {
        openWhenLoaded(ALERT_LOCATION_TIMEOUT) { it.id == id }
        updateLocations()
    }

    private fun openWhenLoaded(timeout: Duration, isLocation: (WeatherLocation) -> Boolean) {
        pendingLocation = isLocation
        openPendingLocationIfLoaded()
        viewModelScope.launch {
            // Without weather for it by now, a later refresh must not pull the user away from another city.
            delay(timeout)
            if (pendingLocation === isLocation) pendingLocation = null
        }
    }

    fun onAddedLocationOpened() {
        setState { it.copy(locationToOpen = null) }
    }

    private fun openPendingLocationIfLoaded() {
        val isLocation = pendingLocation ?: return
        val location = viewState.value.locationsList.find(isLocation) ?: return
        pendingLocation = null
        setState { it.copy(selectedWeatherLocation = location, locationToOpen = location.id) }
    }

    fun openLocation(
        latitude: Double,
        longitude: Double,
    ) {
        viewModelScope.launch {
            getLocationByLatLongUseCase(latitude, longitude)
                .catch { }
                .firstOrNull { weatherLocation ->
                    if (weatherLocation != null) {
                        setState {
                            it.copy(selectedWeatherLocation = weatherLocation)
                        }
                        setEffect {
                            HomeViewEffect.OpenLocation(
                                id = weatherLocation.id,
                                page = viewState.value.locationsList.indexOfFirst { it.id == weatherLocation.id },
                            )
                        }
                    }
                    return@firstOrNull true
                }

        }
    }

    private fun getSelectedLocation(weatherLocation: WeatherLocation?): WeatherLocation? {
        return if (weatherLocation == viewState.value.selectedWeatherLocation) {
            null
        } else {
            weatherLocation
        }
    }

    private fun Throwable.handleError() {
        val error = when(this) {
            is IOException -> R.string.internet_error
            else -> R.string.generic_error
        }
        setEffect { Error(error) }
    }
}