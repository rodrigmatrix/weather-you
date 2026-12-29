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

class AddLocationUseCase(
    private val weatherRepository: WeatherRepository,
    private val getPlusPlanLimitsUseCase: GetPlusPlanLimitsUseCase,
    private val settingsRepository: SettingsRepository,
) {

    /**
     * Returns the allowed location limit when the current plan is already full, or null when
     * another location can still be added. Used to surface the upgrade screen before running
     * rewarded ads or attempting a write.
     */
    suspend fun reachedLimit(): Int? {
        val locationsCount = weatherRepository.getLocationsSize().first()
        val allowedLocations = getPlusPlanLimitsUseCase().limitFor(resolvePlanTier())
        return allowedLocations.takeIf { locationsCount >= it }
    }

    /** A city that is already in the list only has to be opened, even when the plan is full. */
    suspend fun isSaved(latitude: Double, longitude: Double): Boolean =
        weatherRepository.getLocationsList().first().any {
            !it.isCurrentLocation && it.latitude == latitude && it.longitude == longitude
        }

    operator fun invoke(
        name: String,
        latitude: Double,
        longitude: Double,
        countryCode: String,
        ignoreLocationLimit: Boolean = false,
    ): Flow<Unit> {
        return flow {
            if (!ignoreLocationLimit) {
                val allowedLocations = reachedLimit()
                if (allowedLocations != null) {
                    throw LocationLimitException(allowedLocations)
                }
            }
            emitAll(weatherRepository.addLocation(name, latitude, longitude, countryCode))
        }
    }

    private suspend fun resolvePlanTier(): PremiumPlanTier {
        val persistedTier = settingsRepository.getPremiumPlanTier().firstOrNull()
            ?: PremiumPlanTier.FREE
        return if (
            persistedTier == PremiumPlanTier.FREE &&
            settingsRepository.getIsPremiumUser().firstOrNull() == true
        ) {
            PremiumPlanTier.LIFETIME
        } else {
            persistedTier
        }
    }
}
