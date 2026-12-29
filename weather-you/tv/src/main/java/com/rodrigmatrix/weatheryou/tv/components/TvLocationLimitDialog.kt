package com.rodrigmatrix.weatheryou.tv.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItem
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.Text
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouSpacing
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as Strings
import com.rodrigmatrix.weatheryou.domain.model.PLUS_AVAILABLE
import com.rodrigmatrix.weatheryou.domain.model.PaywallOfferVariant
import com.rodrigmatrix.weatheryou.domain.repository.RemoteConfigRepository
import com.rodrigmatrix.weatheryou.domain.usecase.GetPlusPlanLimitsUseCase
import org.koin.compose.koinInject

/**
 * 10-foot upgrade dialog shown on Android TV when a free user hits the saved-location limit in
 * Search. AdMob-free and purchase-free by design: it presents the variant-aware Plus benefits and
 * points to the TV About / WeatherYou Plus card (purchases are completed on the phone with the
 * same Google account and sync automatically).
 */
@Composable
fun TvLocationLimitDialog(
    limit: Int,
    onDismiss: () -> Unit,
    onOpenUpgrade: () -> Unit,
    remoteConfigRepository: RemoteConfigRepository = koinInject(),
    getPlusPlanLimitsUseCase: GetPlusPlanLimitsUseCase = koinInject(),
) {
    val variant = remember(remoteConfigRepository) {
        PaywallOfferVariant.fromRemoteConfig(
            remoteConfigRepository.getString("paywall_offer_variant"),
        )
    }
    val limits = remember(getPlusPlanLimitsUseCase) { getPlusPlanLimitsUseCase() }
    val isSubscription = variant == PaywallOfferVariant.SUBSCRIPTION
    val plusLimit = if (isSubscription) limits.subscription else limits.lifetime
    val accent = WeatherYouTheme.colorScheme.primary
    val dialogShape = RoundedCornerShape(28.dp)
    val itemShape = RoundedCornerShape(16.dp)
    val bodyColor = Color(0xCCEBF4FF)
    val handleColor = Color(0xFF0D1320)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .widthIn(min = 420.dp, max = 540.dp)
                .clip(dialogShape)
                .background(Color(0xF2121B2D))
                .border(1.dp, Color.White.copy(alpha = 0.14f), dialogShape)
                .padding(WeatherYouSpacing.XLarge),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f)),
                ) {
                    Icon(
                        imageVector = if (PLUS_AVAILABLE) Icons.Rounded.WorkspacePremium else Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = stringResource(
                        if (PLUS_AVAILABLE) Strings.string.plus_brand_name else Strings.string.location_limit_badge,
                    ),
                    color = Color.White,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
            }

            Text(
                text = stringResource(
                    if (PLUS_AVAILABLE) Strings.string.location_limit_upgrade_title else Strings.string.location_limit_title,
                    limit,
                ),
                color = Color.White,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 29.sp,
            )

            Text(
                text = stringResource(
                    when {
                        !PLUS_AVAILABLE -> Strings.string.location_limit_body
                        isSubscription -> Strings.string.location_limit_upgrade_body_subscription
                        else -> Strings.string.location_limit_upgrade_body_one_time
                    },
                ),
                color = bodyColor,
                fontFamily = FontFamily.SansSerif,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )

            Spacer(Modifier.height(WeatherYouSpacing.XSmall))

            if (PLUS_AVAILABLE) {
                Column(verticalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Small)) {
                    TvBenefitRow(
                        icon = Icons.Rounded.LocationOn,
                        title = stringResource(
                            if (isSubscription) {
                                Strings.string.plus_benefit_locations_sub
                            } else {
                                Strings.string.plus_benefit_locations_lifetime
                            },
                            plusLimit,
                        ),
                        accent = accent,
                    )
                    TvBenefitRow(
                        icon = if (isSubscription) Icons.Rounded.Block else Icons.Rounded.Verified,
                        title = stringResource(
                            if (isSubscription) {
                                Strings.string.plus_benefit_ad_free
                            } else {
                                Strings.string.plus_benefit_ad_free_forever
                            },
                        ),
                        accent = accent,
                    )
                    TvBenefitRow(
                        icon = Icons.Rounded.Devices,
                        title = stringResource(Strings.string.plus_benefit_multi_device),
                        accent = accent,
                    )
                    TvBenefitRow(
                        icon = Icons.Rounded.Watch,
                        title = stringResource(Strings.string.plus_benefit_wear_os),
                        accent = accent,
                    )
                }

                Text(
                    text = stringResource(
                        if (isSubscription) {
                            Strings.string.tv_location_limit_upgrade_benefits_sub
                        } else {
                            Strings.string.tv_location_limit_upgrade_benefits_lifetime
                        },
                        plusLimit,
                    ),
                    color = bodyColor,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(top = 2.dp),
                )

                ListItem(
                    selected = false,
                    onClick = onOpenUpgrade,
                    shape = ListItemDefaults.shape(shape = itemShape),
                    // Growing on focus would push the row past the margins of the dialog.
                    scale = ListItemDefaults.scale(focusedScale = 1f),
                    colors = ListItemDefaults.colors(
                        containerColor = accent.copy(alpha = 0.32f),
                        contentColor = Color.White,
                        focusedContainerColor = accent,
                        focusedContentColor = handleColor,
                    ),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    headlineContent = {
                        Text(
                            text = stringResource(Strings.string.tv_location_limit_upgrade_action),
                            style = WeatherYouTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    },
                )
            }
            ListItem(
                selected = false,
                onClick = onDismiss,
                shape = ListItemDefaults.shape(shape = itemShape),
                // Growing on focus would push the row past the margins of the dialog.
                scale = ListItemDefaults.scale(focusedScale = 1f),
                colors = ListItemDefaults.colors(
                    containerColor = Color.White.copy(alpha = 0.08f),
                    contentColor = Color.White,
                    focusedContainerColor = Color.White.copy(alpha = 0.20f),
                    focusedContentColor = Color.White,
                ),
                leadingContent = {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                headlineContent = {
                    Text(
                        text = stringResource(
                            if (PLUS_AVAILABLE) Strings.string.location_limit_upgrade_not_now else Strings.string.nav_close,
                        ),
                        style = WeatherYouTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun TvBenefitRow(
    icon: ImageVector,
    title: String,
    accent: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f)),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = title,
            color = Color.White,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 19.sp,
        )
    }
}
