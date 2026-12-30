package com.rodrigmatrix.weatheryou.tv.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouSpacing
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import com.rodrigmatrix.weatheryou.tv.R
import com.rodrigmatrix.weatheryou.tv.ads.TV_AD_PLACEMENT_HOME_RAIL
import com.rodrigmatrix.weatheryou.tv.ads.TvAdAction
import com.rodrigmatrix.weatheryou.tv.ads.TvAdCampaign
import com.rodrigmatrix.weatheryou.tv.ads.TvAdRepository
import org.koin.compose.koinInject

@Stable
class TvAdSlotUi(
    val campaign: TvAdCampaign,
    val onClick: () -> Unit,
    val onDismiss: () -> Unit,
)

/**
 * Resolves and tracks the TV ad shown in a placement.
 *
 * Hidden for premium users (WeatherYou Plus is ad-free on TV too), records one impression per
 * displayed campaign and keeps dismissal state in [TvAdRepository]. Returns null when no
 * campaign is eligible, so callers can omit the slot item entirely.
 */
@Composable
fun rememberTvAdSlot(
    onOpenAbout: () -> Unit,
    placement: String = TV_AD_PLACEMENT_HOME_RAIL,
    repository: TvAdRepository = koinInject(),
    settingsRepository: SettingsRepository = koinInject(),
    analytics: Analytics = koinInject(),
): TvAdSlotUi? {
    // Default true until the persisted entitlement loads so premium users never see an ad flash.
    val isPremium by settingsRepository.getIsPremiumUser().collectAsState(initial = true)
    var campaign by remember(placement) { mutableStateOf<TvAdCampaign?>(null) }

    LaunchedEffect(isPremium, placement) {
        campaign = if (isPremium) null else repository.loadCampaign(placement)
    }

    val active = campaign?.takeIf { !isPremium } ?: return null

    LaunchedEffect(active.id) {
        repository.recordImpression(active)
        analytics.log(
            AnalyticsEvent.TV_AD_IMPRESSION,
            AnalyticsParam.CAMPAIGN_ID to active.id,
            AnalyticsParam.PLACEMENT to active.placement,
        )
    }

    return TvAdSlotUi(
        campaign = active,
        onClick = {
            analytics.log(
                AnalyticsEvent.TV_AD_CLICKED,
                AnalyticsParam.CAMPAIGN_ID to active.id,
                AnalyticsParam.PLACEMENT to active.placement,
            )
            when (active.action) {
                TvAdAction.OPEN_ABOUT -> onOpenAbout()
                TvAdAction.NONE -> Unit
            }
        },
        onDismiss = {
            repository.dismiss(active)
            analytics.log(
                AnalyticsEvent.TV_AD_DISMISSED,
                AnalyticsParam.CAMPAIGN_ID to active.id,
                AnalyticsParam.PLACEMENT to active.placement,
            )
            campaign = null
        },
    )
}

/**
 * 10-foot native sponsored card for Android TV.
 *
 * First-party Compose only: the Google Mobile Ads SDK does not support Android TV. The card
 * never links to a web page or the Play Store (Play TV criteria TV-AU/TV-AA); the only actions
 * are an in-app destination and a D-pad reachable dismiss button.
 */
@Composable
fun TvAdCard(
    campaign: TvAdCampaign,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WeatherYouTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    val hasCta = campaign.action != TvAdAction.NONE
    val ctaLabel = campaign.ctaLabel.ifBlank { stringResource(R.string.tv_ad_learn_more) }

    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.surfaceContainerHigh.copy(alpha = 0.88f))
            .border(
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f)),
                shape = shape,
            ),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Small),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = WeatherYouSpacing.Medium),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.tv_ad_sponsored),
                    color = colors.onTertiaryContainer,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.tertiaryContainer)
                        .padding(horizontal = WeatherYouSpacing.Small, vertical = 3.dp),
                )
                if (campaign.sponsor.isNotBlank()) {
                    Text(
                        text = campaign.sponsor,
                        color = colors.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Text(
                text = campaign.headline,
                color = colors.onSurface,
                style = WeatherYouTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (campaign.body.isNotBlank()) {
                Text(
                    text = campaign.body,
                    color = colors.onSurfaceVariant,
                    style = WeatherYouTheme.typography.bodySmall.copy(
                        lineHeight = 17.sp,
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Small),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (hasCta) {
                    TvAdPillButton(
                        text = ctaLabel,
                        onClick = onClick,
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        focusedContainerColor = colors.primary,
                        focusedContentColor = colors.onPrimary,
                        borderColor = colors.primary,
                        focusedBorderColor = colors.onSurface,
                        glowColor = colors.primary,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                TvAdPillButton(
                    text = stringResource(R.string.tv_ad_hide),
                    onClick = onDismiss,
                    containerColor = Color.Transparent,
                    contentColor = colors.onSurfaceVariant,
                    focusedContainerColor = colors.surfaceContainerHighest,
                    focusedContentColor = colors.onSurface,
                    borderColor = colors.outlineVariant,
                    focusedBorderColor = colors.onSurfaceVariant,
                    glowColor = colors.onSurfaceVariant,
                    modifier = if (hasCta) Modifier else Modifier.weight(1f, fill = false),
                )
            }
        }
    }
}

@Composable
private fun TvAdPillButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    focusedContainerColor: Color,
    focusedContentColor: Color,
    borderColor: Color,
    focusedBorderColor: Color,
    glowColor: Color,
    modifier: Modifier = Modifier,
) {
    val shape = CircleShape
    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = containerColor,
            contentColor = contentColor,
            focusedContainerColor = focusedContainerColor,
            focusedContentColor = focusedContentColor,
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(
                border = BorderStroke(1.dp, borderColor),
                shape = shape,
            ),
            focusedBorder = Border(
                border = BorderStroke(2.dp, focusedBorderColor),
                shape = shape,
            ),
        ),
        glow = ClickableSurfaceDefaults.glow(
            focusedGlow = Glow(
                elevationColor = glowColor.copy(alpha = 0.40f),
                elevation = 8.dp,
            ),
        ),
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = WeatherYouTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = WeatherYouSpacing.Medium, vertical = WeatherYouSpacing.Small),
        )
    }
}
