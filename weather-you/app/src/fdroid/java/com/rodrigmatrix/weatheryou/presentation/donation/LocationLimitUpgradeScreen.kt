package com.rodrigmatrix.weatheryou.presentation.donation

import androidx.compose.runtime.Composable
import com.rodrigmatrix.weatheryou.domain.model.PremiumPlanTier

/** F-Droid builds have no Google Play Billing, so there is no plan to offer at the limit. */
@Composable
fun LocationLimitUpgradeScreen(
    onDismiss: () -> Unit,
    onManageLocations: () -> Unit,
    initialLimit: Int = PremiumPlanTier.FREE.defaultLocationLimit,
    @Suppress("UNUSED_PARAMETER") onPlusActive: () -> Unit = onDismiss,
) = LocationLimitScreen(
    onDismiss = onDismiss,
    onManageLocations = onManageLocations,
    initialLimit = initialLimit,
)
