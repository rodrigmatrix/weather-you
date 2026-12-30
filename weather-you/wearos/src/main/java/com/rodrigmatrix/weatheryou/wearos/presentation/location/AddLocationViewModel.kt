package com.rodrigmatrix.weatheryou.wearos.presentation.location

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.core.viewmodel.ViewModel
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.exception.LocationLimitException
import com.rodrigmatrix.weatheryou.domain.model.City
import com.rodrigmatrix.weatheryou.domain.model.SearchAutocompleteLocation
import com.rodrigmatrix.weatheryou.domain.usecase.AddLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetFamousLocationsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.SearchLocationUseCase
import com.rodrigmatrix.weatheryou.wearos.presentation.location.AddLocationViewEffect.LocationAdded
import com.rodrigmatrix.weatheryou.wearos.presentation.location.AddLocationViewEffect.ShowError
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val METHOD_SEARCH = "search"
private const val METHOD_SUGGESTION = "suggestion"

class AddLocationViewModel(
    private val addLocationUseCase: AddLocationUseCase,
    private val getFamousLocationsUseCase: GetFamousLocationsUseCase,
    private val searchLocationUseCase: SearchLocationUseCase,
    private val firebaseCrashlytics: FirebaseCrashlytics,
    private val analytics: Analytics,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel<AddLocationViewState, AddLocationViewEffect>(AddLocationViewState()) {

    init {
        getFamousLocations()
    }

    fun addLocation(location: SearchAutocompleteLocation?) {
        setState { it.copy(isAddingLocation = true) }
        viewModelScope.launch {
            if (location != null) {
                if (withContext(coroutineDispatcher) { addLocationUseCase.isSaved(location.lat, location.long) }) {
                    setEffect { LocationAdded(location.lat, location.long) }
                    setState { AddLocationViewState(famousLocations = it.famousLocations) }
                    return@launch
                }
                addLocationUseCase(
                    location.name,
                    location.lat,
                    location.long,
                    location.countryCode,
                ).flowOn(coroutineDispatcher)
                    .catch { exception ->
                        exception.handleError()
                    }
                    .collect {
                        logAdded(METHOD_SEARCH)
                        setEffect { LocationAdded(location.lat, location.long) }
                        setState { AddLocationViewState() }
                        getFamousLocations()
                    }
            }
        }
    }

    fun addFamousLocation(city: City, context: Context) {
        setState { it.copy(isAddingLocation = true) }
        viewModelScope.launch {
            if (withContext(coroutineDispatcher) { addLocationUseCase.isSaved(city.lat, city.long) }) {
                setEffect { LocationAdded(city.lat, city.long) }
                setState { AddLocationViewState(famousLocations = it.famousLocations) }
                return@launch
            }
            addLocationUseCase(
                context.getString(city.name),
                city.lat,
                city.long,
                city.countryCode,
            ).flowOn(coroutineDispatcher)
                .catch { exception ->
                    exception.handleError()
                }
                .collect {
                    logAdded(METHOD_SUGGESTION)
                    setEffect { LocationAdded(city.lat, city.long) }
                    setState { AddLocationViewState() }
                    getFamousLocations()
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
                    setState { it.copy(famousLocations = famousLocationsList) }
                }
        }
    }

    fun onQueryChanged(searchText: String) {
        setState {
            it.copy(
                searchText = searchText,
                searchHelperText = when {
                    searchText.length < 3 && searchText.isNotEmpty() -> "Keep Typing"
                    searchText.length >= 3 -> "Tap search icon to search"
                    else -> ""
                },
            )
        }
    }

    fun search() {
        viewModelScope.launch {
            searchLocationUseCase(viewState.value.searchText)
                .flowOn(coroutineDispatcher)
                .onStart {
                    setState {
                        it.copy(isLoadingLocations = true)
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
                            searchedLocations = locations,
                            showEmptyState = locations.isEmpty(),
                            showClickToSearch = false,
                            isLoadingLocations = false,
                        )
                    }
                }
        }
    }

    private fun logAdded(method: String) =
        analytics.log(AnalyticsEvent.LOCATION_ADDED, AnalyticsParam.METHOD to method)

    private fun Throwable.handleError() {
        if (this is LocationLimitException) {
            analytics.log(AnalyticsEvent.LOCATION_LIMIT_REACHED, AnalyticsParam.LIMIT to locationLimit)
        } else {
            firebaseCrashlytics.recordException(this)
            analytics.logError(AnalyticsEvent.LOCATION_ADD_FAILED, this)
        }
        val exception = when (this) {
            is LocationLimitException -> R.string.add_location_limit_error
            else -> R.string.add_location_error
        }
        setEffect { ShowError(exception) }
        setState { it.copy(isLoadingLocations = false, isAddingLocation = false) }
    }

    private fun Throwable.logError() {
        firebaseCrashlytics.recordException(this)
        setEffect { AddLocationViewEffect.ShowErrorString(this.toString()) }
        setState { it.copy(isLoadingLocations = false, isAddingLocation = false) }
    }
}