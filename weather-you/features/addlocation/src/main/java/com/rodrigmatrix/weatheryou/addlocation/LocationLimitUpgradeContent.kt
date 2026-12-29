package com.rodrigmatrix.weatheryou.addlocation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.model.PaywallOfferVariant
import com.rodrigmatrix.weatheryou.domain.R as Strings

/**
 * Contextual header rendered at the top of the WeatherYou Plus paywall card when the user hits
 * the free saved-location limit. Shows why the upgrade was requested, the variant-specific value
 * proposition and a segmented capacity meter (full free plan + one ghost slot for Plus).
 */
@Composable
fun LocationLimitUpgradeHero(
    savedLocations: Int,
    freeLocationLimit: Int,
    variant: PaywallOfferVariant,
    modifier: Modifier = Modifier,
) {
    val colors = WeatherYouTheme.colorScheme
    val safeLimit = freeLocationLimit.coerceAtLeast(1)
    val shownSaved = savedLocations.coerceIn(0, safeLimit)
    val bodyRes = when (variant) {
        PaywallOfferVariant.SUBSCRIPTION -> Strings.string.location_limit_upgrade_body_subscription
        PaywallOfferVariant.ONE_TIME -> Strings.string.location_limit_upgrade_body_one_time
    }
    val progressText = stringResource(
        Strings.string.location_limit_upgrade_progress,
        shownSaved,
        safeLimit,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = colors.primary,
            contentColor = colors.onPrimary,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = stringResource(Strings.string.location_limit_upgrade_badge),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 0.4.sp,
                )
            }
        }

        Text(
            text = stringResource(Strings.string.location_limit_upgrade_title, safeLimit),
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            lineHeight = 31.sp,
            letterSpacing = (-0.5).sp,
            color = colors.onSurface,
            modifier = Modifier.fillMaxWidth(),
        )

        Text(
            text = stringResource(bodyRes),
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = colors.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            val segmentCount = safeLimit.coerceAtMost(MAX_METER_SEGMENTS)
            CapacityMeter(
                segmentCount = segmentCount,
                filledSegments = ((shownSaved.toFloat() / safeLimit) * segmentCount)
                    .toInt()
                    .coerceIn(0, segmentCount),
                filledColor = colors.primary,
                ghostColor = colors.outlineVariant.copy(alpha = 0.7f),
                contentDescription = progressText,
            )
            Text(
                text = progressText,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

private const val MAX_METER_SEGMENTS = 8

/**
 * Segmented plan-capacity meter. One segment per free location (capped at [MAX_METER_SEGMENTS]);
 * all free segments are filled when the limit is reached, followed by one ghost segment that hints
 * at the extra room available with Plus.
 */
@Composable
private fun CapacityMeter(
    segmentCount: Int,
    filledSegments: Int,
    filledColor: androidx.compose.ui.graphics.Color,
    ghostColor: androidx.compose.ui.graphics.Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clearAndSetSemantics { this.contentDescription = contentDescription },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        repeat(segmentCount) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        color = if (index < filledSegments) filledColor else ghostColor,
                        shape = CircleShape,
                    ),
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(
                    color = filledColor.copy(alpha = 0.16f),
                    shape = CircleShape,
                ),
        )
    }
}

/**
 * 2x2 benefit grid shown under the limit hero. Copy follows the active A/B paywall arm
 * (subscription vs one-time lifetime) and reflects the live Remote Config limits.
 */
@Composable
fun LocationLimitUpgradeBenefits(
    variant: PaywallOfferVariant,
    freeLocationLimit: Int,
    subscriptionLocationLimit: Int,
    lifetimeLocationLimit: Int,
    modifier: Modifier = Modifier,
) {
    val isSubscription = variant == PaywallOfferVariant.SUBSCRIPTION
    val plusLimit = if (isSubscription) subscriptionLocationLimit else lifetimeLocationLimit
    val extraPlaces = (plusLimit - freeLocationLimit).coerceAtLeast(0)

    val locationsDetail = if (extraPlaces > 0) {
        stringResource(Strings.string.location_limit_upgrade_benefit_locations_detail, extraPlaces)
    } else {
        stringResource(Strings.string.location_limit_upgrade_benefit_locations_detail_fallback)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BenefitRow {
            LimitBenefitTile(
                icon = Icons.Rounded.LocationOn,
                title = stringResource(
                    if (isSubscription) {
                        Strings.string.plus_benefit_locations_sub
                    } else {
                        Strings.string.plus_benefit_locations_lifetime
                    },
                    plusLimit,
                ),
                detail = locationsDetail,
                highlighted = true,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            LimitBenefitTile(
                icon = if (isSubscription) Icons.Rounded.Block else Icons.Rounded.Verified,
                title = stringResource(
                    if (isSubscription) {
                        Strings.string.plus_benefit_ad_free
                    } else {
                        Strings.string.plus_benefit_ad_free_forever
                    },
                ),
                detail = stringResource(Strings.string.location_limit_upgrade_benefit_ad_free_detail),
                highlighted = false,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
        BenefitRow {
            LimitBenefitTile(
                icon = Icons.Rounded.Devices,
                title = stringResource(Strings.string.plus_benefit_multi_device),
                detail = stringResource(Strings.string.location_limit_upgrade_benefit_multi_device_detail),
                highlighted = false,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            LimitBenefitTile(
                icon = Icons.Rounded.Watch,
                title = stringResource(Strings.string.plus_benefit_wear_os),
                detail = stringResource(Strings.string.location_limit_upgrade_benefit_wear_os_detail),
                highlighted = false,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun BenefitRow(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

@Composable
private fun LimitBenefitTile(
    icon: ImageVector,
    title: String,
    detail: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = WeatherYouTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    Surface(
        shape = shape,
        color = if (highlighted) {
            colors.primaryContainer.copy(alpha = 0.72f)
        } else {
            colors.surfaceContainerHigh.copy(alpha = 0.9f)
        },
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) {
                colors.primary.copy(alpha = 0.55f)
            } else {
                colors.outlineVariant.copy(alpha = 0.55f)
            },
        ),
        modifier = modifier.heightIn(min = 116.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = if (highlighted) colors.primary else colors.secondaryContainer,
                contentColor = if (highlighted) colors.onPrimary else colors.onSecondaryContainer,
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    color = colors.onSurface,
                    textAlign = TextAlign.Start,
                )
                Text(
                    text = detail,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = if (highlighted) {
                        colors.onPrimaryContainer.copy(alpha = 0.85f)
                    } else {
                        colors.onSurfaceVariant
                    },
                )
            }
        }
    }
}
