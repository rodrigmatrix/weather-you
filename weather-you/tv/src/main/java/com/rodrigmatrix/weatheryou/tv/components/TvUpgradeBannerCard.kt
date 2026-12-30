package com.rodrigmatrix.weatheryou.tv.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouSpacing
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.PLUS_AVAILABLE
import com.rodrigmatrix.weatheryou.domain.model.PaywallOfferVariant
import com.rodrigmatrix.weatheryou.domain.repository.RemoteConfigRepository
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import org.koin.compose.koinInject

private const val FLAG_TV_SHOW_UPGRADE_BANNER = "tv_show_upgrade_banner"
private const val FLAG_PAYWALL_OFFER_VARIANT = "paywall_offer_variant"

/**
 * AdMob-policy-safe non-intrusive Weather You Plus upgrade banner for Android TV.
 * Uses zero AdMob/GMA SDK code and navigates to the TV About / Pro info screen on D-pad select.
 */
@Composable
fun TvUpgradeBannerCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    remoteConfigRepository: RemoteConfigRepository = koinInject(),
    settingsRepository: SettingsRepository = koinInject(),
    analytics: Analytics = koinInject(),
) {
    if (!PLUS_AVAILABLE) return

    // Default true until persisted entitlement loads so premium users never see a flash.
    val isPremium by settingsRepository.getIsPremiumUser().collectAsState(initial = true)
    val isBannerDisabled = remoteConfigRepository
        .getString(FLAG_TV_SHOW_UPGRADE_BANNER)
        .trim()
        .equals("false", ignoreCase = true)

    if (isPremium || isBannerDisabled) {
        return
    }

    val variant = PaywallOfferVariant.fromRemoteConfig(
        remoteConfigRepository.getString(FLAG_PAYWALL_OFFER_VARIANT),
    )

    val (headline, subtitle) = when (variant) {
        PaywallOfferVariant.SUBSCRIPTION -> {
            "Weather You Plus" to "Up to 20 cities, synced with your phone and watch. 7-day free trial"
        }

        PaywallOfferVariant.ONE_TIME -> {
            "Weather You Plus: pay once" to "Up to 10 cities, synced with your phone and watch. Yours forever"
        }
    }

    LaunchedEffect(variant.remoteValue) {
        analytics.log(
            AnalyticsEvent.TV_UPGRADE_BANNER_VIEWED,
            AnalyticsParam.VARIANT to variant.remoteValue,
        )
    }

    val colors = WeatherYouTheme.colorScheme
    val cardShape = RoundedCornerShape(20.dp)

    TvCard(
        onClick = {
            analytics.log(
                AnalyticsEvent.TV_UPGRADE_BANNER_CLICKED,
                AnalyticsParam.VARIANT to variant.remoteValue,
            )
            onClick()
        },
        shape = CardDefaults.shape(shape = cardShape),
        colors = CardDefaults.colors(
            containerColor = colors.primaryContainer.copy(alpha = 0.35f),
            contentColor = colors.onPrimaryContainer,
            focusedContainerColor = colors.primaryContainer.copy(alpha = 0.65f),
            focusedContentColor = colors.onPrimaryContainer,
        ),
        scale = CardDefaults.scale(focusedScale = 1.04f),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.30f)),
                shape = cardShape,
            ),
            focusedBorder = Border(
                border = BorderStroke(2.dp, colors.primary),
                shape = cardShape,
            ),
        ),
        glow = CardDefaults.glow(
            focusedGlow = Glow(
                elevationColor = colors.primary.copy(alpha = 0.35f),
                elevation = 8.dp,
            ),
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WeatherYouSpacing.CardHorizontal, vertical = WeatherYouSpacing.CardVertical),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.primary.copy(alpha = 0.24f)),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Text(
                    text = headline,
                    color = colors.onSurface,
                    style = WeatherYouTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                text = subtitle,
                color = colors.onSurfaceVariant,
                style = WeatherYouTheme.typography.bodySmall.copy(
                    lineHeight = 17.sp,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.primary)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "Learn more",
                    color = colors.onPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                )
            }
        }
    }
}
