package com.rodrigmatrix.weatheryou.domain.model

/**
 * Resolved saved-location limits for the three plan tiers, read from Firebase Remote Config with
 * [PremiumPlanTier.defaultLocationLimit] as fallback. Single source of truth for both enforcement
 * ([com.rodrigmatrix.weatheryou.domain.usecase.AddLocationUseCase]) and paywall copy.
 */
data class PlusPlanLimits(
    val free: Int,
    val subscription: Int,
    val lifetime: Int,
) {
    fun limitFor(tier: PremiumPlanTier): Int = when (tier) {
        PremiumPlanTier.FREE -> free
        PremiumPlanTier.SUBSCRIPTION -> subscription
        PremiumPlanTier.LIFETIME -> lifetime
    }
}
