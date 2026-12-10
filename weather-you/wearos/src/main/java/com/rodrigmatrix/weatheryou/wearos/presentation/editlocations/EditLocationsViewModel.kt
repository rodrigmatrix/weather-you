package com.rodrigmatrix.weatheryou.wearos.presentation.editlocations

import androidx.lifecycle.viewModelScope
import com.rodrigmatrix.weatheryou.core.viewmodel.ViewModel
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.usecase.DeleteLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.UpdateLocationsListOrderUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch

class EditLocationsViewModel(
    private val getLocationsUseCase: GetLocationsUseCase,
    private val updateLocationsListOrderUseCase: UpdateLocationsListOrderUseCase,
    private val deleteLocationUseCase: DeleteLocationUseCase,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel<EditLocationsViewState, EditLocationsViewEffect>(EditLocationsViewState()) {

    init {
        loadLocations()
    }

    fun loadLocations() {
        viewModelScope.launch {
            getLocationsUseCase()
                .distinctUntilChanged()
                .flowOn(coroutineDispatcher)
                .catch { }
                .collect { locations ->
                    setState { it.copy(weatherLocations = locations) }
                }
        }
    }

    fun showDeleteLocation(weatherLocation: WeatherLocation?) {
        setState { it.copy(deletingLocation = weatherLocation) }
    }

    fun deleteLocation() {
        val target = viewState.value.deletingLocation ?: return
        setState { it.copy(deletingLocation = null) }
        viewModelScope.launch {
            deleteLocationUseCase(target)
                .flowOn(coroutineDispatcher)
                .catch { }
                .collect()
        }
    }

    fun moveLocationUp(weatherLocation: WeatherLocation) {
        moveLocation(weatherLocation, delta = -1)
    }

    fun moveLocationDown(weatherLocation: WeatherLocation) {
        moveLocation(weatherLocation, delta = 1)
    }

    private fun moveLocation(weatherLocation: WeatherLocation, delta: Int) {
        if (weatherLocation.isCurrentLocation) return
        val currentList = viewState.value.weatherLocations
        val fixedCurrent = currentList.filter { it.isCurrentLocation }
        val reorderable = currentList.filterNot { it.isCurrentLocation }.toMutableList()
        val index = reorderable.indexOfFirst { it.id == weatherLocation.id }
        val targetIndex = index + delta
        if (index == -1 || targetIndex !in reorderable.indices) return

        val moved = reorderable.removeAt(index)
        reorderable.add(targetIndex, moved)
        val reindexed = reorderable.mapIndexed { newIndex, location ->
            location.copy(orderIndex = newIndex)
        }
        val updatedList = fixedCurrent + reindexed
        setState { it.copy(weatherLocations = updatedList) }

        viewModelScope.launch {
            updateLocationsListOrderUseCase(reindexed)
                .flowOn(coroutineDispatcher)
                .catch { }
                .collect()
        }
    }
}
