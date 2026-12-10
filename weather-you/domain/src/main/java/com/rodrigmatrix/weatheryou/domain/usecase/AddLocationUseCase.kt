package com.rodrigmatrix.weatheryou.domain.usecase

import com.rodrigmatrix.weatheryou.domain.exception.LocationLimitException
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import com.rodrigmatrix.weatheryou.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow

private const val MAX_LOCATIONS_KEY = "locations_limit"

class AddLocationUseCase(
    private val weatherRepository: WeatherRepository,
    private val getRemoteConfigLongUseCase: GetRemoteConfigLongUseCase,
    private val settingsRepository: SettingsRepository,
) {

    operator fun invoke(
        name: String,
        latitude: Double,
        longitude: Double,
        countryCode: String,
    ): Flow<Unit> {
        return flow {
            val locationsCount = weatherRepository.getLocationsSize().firstOrNull() ?: 0
            var maxLocations = runCatching {
                getRemoteConfigLongUseCase(MAX_LOCATIONS_KEY).toInt()
            }.getOrDefault(4)
            if (maxLocations <= 0) {
                maxLocations = 4
            }
            val isPremium = settingsRepository.getIsPremiumUser().firstOrNull() == true
            val allowedLocations = if (isPremium) 10 else maxLocations
            if (locationsCount >= allowedLocations) {
                throw LocationLimitException(allowedLocations)
            } else {
                emitAll(weatherRepository.addLocation(name, latitude, longitude, countryCode))
            }
        }
    }
}
