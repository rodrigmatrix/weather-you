package com.rodrigmatrix.weatheryou.presentation.donation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.model.PaywallOfferVariant
import com.rodrigmatrix.weatheryou.domain.model.PremiumPlanTier
import com.rodrigmatrix.weatheryou.domain.repository.RemoteConfigRepository
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import com.rodrigmatrix.weatheryou.domain.usecase.GetPlusPlanLimitsUseCase
import org.koin.compose.koinInject
import com.rodrigmatrix.weatheryou.domain.R as DomainStrings

/** One line about WeatherYou Plus. The plans and prices are on [PlusScreen]. */
@Composable
fun PlusCard(onClick: () -> Unit) {
    val colors = WeatherYouTheme.colorScheme
    val settingsRepository: SettingsRepository = koinInject()
    val remoteConfigRepository: RemoteConfigRepository = koinInject()
    val getPlusPlanLimitsUseCase: GetPlusPlanLimitsUseCase = koinInject()
    val tierFlow = remember(settingsRepository) { settingsRepository.getPremiumPlanTier() }
    val savedTier by tierFlow.collectAsState(initial = null)
    val tier = savedTier ?: PremiumPlanTier.FREE
    val cities = remember(tier) {
        val offer = PaywallOfferVariant.fromRemoteConfig(
            remoteConfigRepository.getString(REMOTE_CONFIG_PAYWALL_OFFER_VARIANT),
        )
        val shownTier = when {
            tier.isPremium -> tier
            offer == PaywallOfferVariant.ONE_TIME -> PremiumPlanTier.LIFETIME
            else -> PremiumPlanTier.SUBSCRIPTION
        }
        getPlusPlanLimitsUseCase().limitFor(shownTier)
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(32.dp),
        color = colors.primary,
        contentColor = colors.onPrimary,
        modifier = Modifier.fillMaxWidth().semantics { role = Role.Button },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Icon(Icons.Rounded.Star, null, Modifier.size(28.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        if (tier.isPremium) DomainStrings.string.plus_brand_name else DomainStrings.string.plus_get,
                    ),
                    style = WeatherYouTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(DomainStrings.string.plus_card_summary, cities),
                    style = WeatherYouTheme.typography.bodyMedium,
                )
            }
            Surface(shape = CircleShape, color = colors.onPrimary, contentColor = colors.primary) {
                Text(
                    text = stringResource(
                        if (tier.isPremium) {
                            DomainStrings.string.plus_active_badge
                        } else {
                            DomainStrings.string.plus_see_plans
                        },
                    ),
                    style = WeatherYouTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                )
            }
        }
    }
}

/** The plans, or the current plan for people who already have WeatherYou Plus. */
@Composable
fun PlusScreen(onDismiss: () -> Unit, trigger: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(WeatherYouTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        PlusTopBar(onClose = onDismiss)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Box(Modifier.widthIn(max = 640.dp)) { DonationFeatureContent(triggerSource = trigger) }
        }
    }
}
