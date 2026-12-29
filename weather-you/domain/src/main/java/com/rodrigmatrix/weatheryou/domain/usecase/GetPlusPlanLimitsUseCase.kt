package com.rodrigmatrix.weatheryou.domain.usecase

import com.rodrigmatrix.weatheryou.domain.model.PlusPlanLimits
import com.rodrigmatrix.weatheryou.domain.model.PremiumPlanTier

private const val FREE_LOCATIONS_LIMIT_KEY = "locations_limit"
private const val SUBSCRIPTION_LOCATIONS_LIMIT_KEY = "subscription_locations_limit"
private const val LIFETIME_LOCATIONS_LIMIT_KEY = "lifetime_locations_limit"

class GetPlusPlanLimitsUseCase(
    private val getRemoteConfigLongUseCase: GetRemoteConfigLongUseCase,
) {

    operator fun invoke(): PlusPlanLimits = PlusPlanLimits(
        free = resolveLimit(FREE_LOCATIONS_LIMIT_KEY, PremiumPlanTier.FREE.defaultLocationLimit),
        subscription = resolveLimit(
            SUBSCRIPTION_LOCATIONS_LIMIT_KEY,
            PremiumPlanTier.SUBSCRIPTION.defaultLocationLimit,
        ),
        lifetime = resolveLimit(
            LIFETIME_LOCATIONS_LIMIT_KEY,
            PremiumPlanTier.LIFETIME.defaultLocationLimit,
        ),
    )

    private fun resolveLimit(key: String, fallback: Int): Int {
        return getRemoteConfigLongUseCase(key).toInt().takeIf { it > 0 } ?: fallback
    }
}
