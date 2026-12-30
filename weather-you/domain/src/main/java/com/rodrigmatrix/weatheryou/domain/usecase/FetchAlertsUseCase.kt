package com.rodrigmatrix.weatheryou.domain.usecase

import com.rodrigmatrix.weatheryou.domain.model.LocationAlerts
import com.rodrigmatrix.weatheryou.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow

class FetchAlertsUseCase(
    private val weatherRepository: WeatherRepository,
) {

    operator fun invoke(onlyCurrentLocation: Boolean): Flow<List<LocationAlerts>> {
        return weatherRepository.fetchAlerts(onlyCurrentLocation)
    }
}
