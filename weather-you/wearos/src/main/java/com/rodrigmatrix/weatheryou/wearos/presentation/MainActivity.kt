package com.rodrigmatrix.weatheryou.wearos.presentation

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouCurrentDestination
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouParticleState
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.analytics.OpenSource
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.wearos.BuildConfig
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.wearos.presentation.navigation.WeatherYouWearNavHost
import com.rodrigmatrix.weatheryou.wearos.surfaces.PageRequest
import com.rodrigmatrix.weatheryou.wearos.surfaces.WatchSurfaces
import com.rodrigmatrix.weatheryou.wearos.surfaces.pageRequest
import com.rodrigmatrix.weatheryou.wearos.sync.EntitlementRefreshResult
import com.rodrigmatrix.weatheryou.wearos.sync.refreshEntitlementFromPhone
import com.rodrigmatrix.weatheryou.wearos.theme.WeatherYouTheme
import kotlinx.coroutines.flow.first
import org.koin.android.ext.android.get
import org.koin.compose.koinInject

class MainActivity : ComponentActivity() {

    private var resumedOnce = false
    private var requestedPage by mutableStateOf<PageRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            requestedPage = intent.pageRequest()
            logOpened()
        }
        val settingsRepository = get<SettingsRepository>()
        val getAppSettingsUseCase = get<GetAppSettingsUseCase>()
        setContent {
            val appSettings by getAppSettingsUseCase().collectAsState(initial = AppSettings.DEFAULT)
            val themeSettings = remember(appSettings) {
                ThemeSettings(
                    showWeatherAnimations = appSettings.enableWeatherAnimations,
                    enableThemeColorForWeatherAnimations = appSettings.enableThemeColorWithWeatherAnimations,
                )
            }
            val infiniteTransition = rememberInfiniteTransition(label = "particleTick")
            val particleTick by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1_000_000f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 100_000,
                        easing = LinearEasing,
                    ),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "particleTick",
            )
            WeatherYouTheme(themeSettings = themeSettings) {
                CompositionLocalProvider(
                    LocalWeatherYouAppSettings provides appSettings,
                    LocalWeatherYouCurrentDestination provides "",
                    LocalWeatherYouParticleState provides particleTick.toLong(),
                ) {
                    AppScaffold {
                        WatchEntitlementGate(
                            settingsRepository = settingsRepository,
                            content = {
                                WeatherYouWearNavHost(
                                    particleTick = particleTick.toLong(),
                                    requestedPage = requestedPage,
                                    onPageOpened = { requestedPage = null },
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedPage = intent.pageRequest()
        // The launcher only brings the running app back, which is not a new start.
        if (requestedPage != null) logOpened()
    }

    private fun logOpened() = get<Analytics>().log(
        AnalyticsEvent.APP_OPENED,
        AnalyticsParam.SOURCE to if (requestedPage != null) OpenSource.WATCH_SURFACE else OpenSource.LAUNCHER,
    )

    /** New weather, another city or other units may have been picked in the app. */
    override fun onStop() {
        super.onStop()
        WatchSurfaces.redraw(this)
    }

    override fun onResume() {
        super.onResume()
        if (resumedOnce) {
            refreshEntitlementFromPhone(this)
        } else {
            resumedOnce = true
        }
    }
}

@Composable
private fun WatchEntitlementGate(
    settingsRepository: SettingsRepository,
    content: @Composable () -> Unit,
    analytics: Analytics = koinInject(),
) {
    if (BuildConfig.DEBUG) {
        content()
        return
    }

    val context = LocalContext.current
    val isDonor by settingsRepository.getIsPremiumUser().collectAsState(initial = false)
    var isRefreshing by remember { mutableStateOf(true) }
    var refreshResult by remember { mutableStateOf<EntitlementRefreshResult?>(null) }

    val refreshEntitlement = {
        isRefreshing = true
        refreshEntitlementFromPhone(context) { result ->
            refreshResult = result
            isRefreshing = false
        }
    }

    LaunchedEffect(Unit) { refreshEntitlement() }

    // People who wanted the watch app and did not get it, which is a reason to buy Plus.
    LaunchedEffect(refreshResult) {
        val result = refreshResult ?: return@LaunchedEffect
        // The app also opens with the plan it knew before, when the phone does not answer.
        if (result != EntitlementRefreshResult.ENTITLED && !settingsRepository.getIsPremiumUser().first()) {
            analytics.log(AnalyticsEvent.WATCH_PLUS_REQUIRED_VIEWED, AnalyticsParam.REASON to result)
        }
    }

    if (isDonor) {
        content()
    } else {
        val listState = rememberTransformingLazyColumnState()
        val message = when (refreshResult) {
            EntitlementRefreshResult.PHONE_NOT_SYNCED -> R.string.watch_phone_not_synced
            EntitlementRefreshResult.UNAVAILABLE -> R.string.watch_phone_unavailable
            EntitlementRefreshResult.ENTITLED, EntitlementRefreshResult.NOT_ENTITLED, null ->
                R.string.watch_donation_required
        }

        ScreenScaffold(
            scrollState = listState,
            contentPadding = PaddingValues(top = 28.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
            edgeButton = {
                EdgeButton(
                    onClick = refreshEntitlement,
                    enabled = !isRefreshing,
                    buttonSize = EdgeButtonSize.Small,
                ) {
                    Text(
                        text = stringResource(R.string.watch_check_entitlement),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
        ) { contentPadding ->
            TransformingLazyColumn(
                state = listState,
                contentPadding = contentPadding,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer),
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = stringResource(R.string.watch_plus_title),
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
                item {
                    Text(
                        text = stringResource(R.string.watch_plus_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    Text(
                        text = stringResource(
                            if (isRefreshing) R.string.watch_checking_entitlement else message,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                    )
                }
            }
        }
    }
}
