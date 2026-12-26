package com.rodrigmatrix.weatheryou.domain.usecase

import com.rodrigmatrix.weatheryou.domain.exception.LocationLimitException
import com.rodrigmatrix.weatheryou.domain.model.PremiumPlanTier
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import com.rodrigmatrix.weatheryou.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow

private const val MAX_LOCATIONS_KEY = "locations_limit"
private const val LIFETIME_LOCATIONS_LIMIT_KEY = "lifetime_locations_limit"
private const val SUBSCRIPTION_LOCATIONS_LIMIT_KEY = "subscription_locations_limit"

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
        ignoreLocationLimit: Boolean = false,
    ): Flow<Unit> {
        return flow {
            val locationsCount = weatherRepository.getLocationsSize().first()
            val persistedTier = settingsRepository.getPremiumPlanTier().firstOrNull()
                ?: PremiumPlanTier.FREE
            val planTier = if (
                persistedTier == PremiumPlanTier.FREE &&
                settingsRepository.getIsPremiumUser().firstOrNull() == true
            ) {
                PremiumPlanTier.LIFETIME
            } else {
                persistedTier
            }
            val allowedLocations = when (planTier) {
                PremiumPlanTier.SUBSCRIPTION -> getRemoteConfigLongUseCase(SUBSCRIPTION_LOCATIONS_LIMIT_KEY)
                    .toInt()
                    .takeIf { it > 0 } ?: PremiumPlanTier.SUBSCRIPTION.defaultLocationLimit
                PremiumPlanTier.LIFETIME -> getRemoteConfigLongUseCase(LIFETIME_LOCATIONS_LIMIT_KEY)
                    .toInt()
                    .takeIf { it > 0 } ?: PremiumPlanTier.LIFETIME.defaultLocationLimit
                PremiumPlanTier.FREE -> getRemoteConfigLongUseCase(MAX_LOCATIONS_KEY)
                    .toInt()
                    .takeIf { it > 0 } ?: PremiumPlanTier.FREE.defaultLocationLimit
            }
            if (!ignoreLocationLimit && locationsCount >= allowedLocations) {
                throw LocationLimitException(allowedLocations)
            } else {
                emitAll(weatherRepository.addLocation(name, latitude, longitude, countryCode))
            }
        }
    }
}
