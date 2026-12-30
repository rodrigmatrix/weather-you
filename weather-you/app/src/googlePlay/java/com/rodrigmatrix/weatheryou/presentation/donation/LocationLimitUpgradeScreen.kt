package com.rodrigmatrix.weatheryou.presentation.donation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.addlocation.LocationLimitUpgradeBenefits
import com.rodrigmatrix.weatheryou.addlocation.LocationLimitUpgradeHero
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as DomainStrings
import com.rodrigmatrix.weatheryou.domain.analytics.PlusTrigger
import com.rodrigmatrix.weatheryou.domain.model.PremiumPlanTier
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import com.rodrigmatrix.weatheryou.domain.usecase.GetLocationSizeUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetPlusPlanLimitsUseCase
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

/**
 * Full-screen upgrade moment shown when a free user tries to save a location beyond the free
 * plan limit. Leads with the contextual limit state and the WeatherYou Plus benefit grid, then
 * reuses the variant-aware Play Billing paywall (subscription or one-time lifetime) for plans,
 * CTA, purchase status and restore. Returns automatically once Plus becomes active.
 */
@Composable
fun LocationLimitUpgradeScreen(
    onDismiss: () -> Unit,
    onManageLocations: () -> Unit,
    initialLimit: Int = PremiumPlanTier.FREE.defaultLocationLimit,
    onPlusActive: () -> Unit = onDismiss,
) {
    val colors = WeatherYouTheme.colorScheme
    val settingsRepository: SettingsRepository = koinInject()
    val getLocationSizeUseCase: GetLocationSizeUseCase = koinInject()
    val getPlusPlanLimitsUseCase: GetPlusPlanLimitsUseCase = koinInject()

    val planLimits = remember(getPlusPlanLimitsUseCase) { getPlusPlanLimitsUseCase() }
    val freeLocationLimit = initialLimit.takeIf { it > 0 } ?: planLimits.free
    val savedLocationsFlow = remember(getLocationSizeUseCase) { getLocationSizeUseCase() }
    val savedLocations by savedLocationsFlow.collectAsState(initial = freeLocationLimit)
    val planTier by settingsRepository.getPremiumPlanTier()
        .collectAsState(initial = PremiumPlanTier.FREE)

    // If Plus becomes active (real purchase, restore or debug simulation), return to Add Location
    // after a short beat so the confirmation state is visible.
    LaunchedEffect(planTier.isPremium) {
        if (planTier.isPremium) {
            delay(900)
            onPlusActive()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
    ) {
        PlusTopBar(onClose = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                ) {
                    DonationFeatureContent(
                        triggerSource = PlusTrigger.LOCATION_LIMIT,
                        customHeader = { variant ->
                            LocationLimitUpgradeHero(
                                savedLocations = savedLocations,
                                freeLocationLimit = freeLocationLimit,
                                variant = variant,
                            )
                        },
                        customBenefits = { variant ->
                            LocationLimitUpgradeBenefits(
                                variant = variant,
                                freeLocationLimit = freeLocationLimit,
                                subscriptionLocationLimit = planLimits.subscription,
                                lifetimeLocationLimit = planLimits.lifetime,
                            )
                        },
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(DomainStrings.string.location_limit_upgrade_footer_hint),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = onManageLocations) {
                            Text(
                                text = stringResource(DomainStrings.string.location_limit_upgrade_manage_locations),
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                        }
                        TextButton(onClick = onDismiss) {
                            Text(
                                text = stringResource(DomainStrings.string.location_limit_upgrade_not_now),
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }

                Spacer(
                    Modifier.height(
                        24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                    ),
                )
            }
        }
    }
}

@Composable
internal fun PlusTopBar(onClose: () -> Unit) {
    val colors = WeatherYouTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(DomainStrings.string.plus_brand_name),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    color = colors.onSurface,
                )
            }
        }
        Spacer(Modifier.weight(1f))
        FilledTonalIconButton(
            onClick = onClose,
            shape = CircleShape,
            modifier = Modifier.size(44.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(DomainStrings.string.location_limit_upgrade_close),
                tint = colors.onSurface,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
