package com.rodrigmatrix.weatheryou.tv.presentation.details

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.tv.material3.Border
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.Surface
import com.rodrigmatrix.weatheryou.components.WeatherYouDivider
import com.rodrigmatrix.weatheryou.components.details.CurrentWeatherContent
import com.rodrigmatrix.weatheryou.components.details.DayContent
import com.rodrigmatrix.weatheryou.components.details.ExpandedCardContent
import com.rodrigmatrix.weatheryou.components.details.FeelsLikeCardContent
import com.rodrigmatrix.weatheryou.components.details.FutureDaysForecastContent
import com.rodrigmatrix.weatheryou.components.details.HourlyForecastContent
import com.rodrigmatrix.weatheryou.components.details.HumidityCardContent
import com.rodrigmatrix.weatheryou.components.details.PressureCardContent
import com.rodrigmatrix.weatheryou.components.details.SunriseSunsetCardContent
import com.rodrigmatrix.weatheryou.components.details.UvIndexCardContent
import com.rodrigmatrix.weatheryou.components.details.VisibilityCardContent
import com.rodrigmatrix.weatheryou.components.details.WindCardContent
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveAirQualityCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveCloudCoverCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveEntranceRegistry
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveFeelsLikeCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveForecastLens
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveHeroWeather
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveHourlyForecastCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveHumidityCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveMoonCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveNextHourRainCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressivePrecipitationCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressivePressureCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveStaggeredEntrance
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveSunriseSunsetCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveTenDayForecastCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveUvIndexCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveVisibilityCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWindCard
import com.rodrigmatrix.weatheryou.components.expressive.LocalExpressiveEntranceRegistry
import com.rodrigmatrix.weatheryou.components.expressive.LocalIsRaining
import com.rodrigmatrix.weatheryou.components.expressive.expressiveSectionMotion
import com.rodrigmatrix.weatheryou.components.particle.WeatherAnimationsBackground
import com.rodrigmatrix.weatheryou.components.rememberedWhenFocused
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouSpacing
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.extensions.getDateTimeFromTimezone
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.ConditionType
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions.TemperatureType
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.details.ExpressiveWeatherAlertsCard
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.details.hasUpcomingPrecipitation
import com.rodrigmatrix.weatheryou.tv.components.TvCard
import com.rodrigmatrix.weatheryou.tv.presentation.theme.md_theme_dark_secondaryContainer
import kotlinx.coroutines.launch

private val TV_RAINING_CONDITIONS = setOf(
    WeatherCondition.Rain,
    WeatherCondition.HeavyRain,
    WeatherCondition.Drizzle,
    WeatherCondition.Showers,
    WeatherCondition.ScatteredShowers,
    WeatherCondition.MixedRainfall,
    WeatherCondition.FreezingRain,
    WeatherCondition.FreezingDrizzle,
    WeatherCondition.Thunderstorm,
    WeatherCondition.Thunderstorms,
    WeatherCondition.SevereThunderstorm,
    WeatherCondition.ScatteredThunderstorms,
    WeatherCondition.IsolatedThunderstorms,
)

/**
 * Material 3 Expressive Android TV Weather Details Observatory pane.
 * Shares the unified live sky rendered by [TvWeatherLocationsScreen] and provides
 * 10-foot D-pad navigable forecast lenses, interactive bento instruments, and overlays.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TvExpressiveWeatherDetailsPane(
    weatherLocation: WeatherLocation,
    selectedHourIndex: Int,
    onHourSelected: (Int) -> Unit,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onOpenConditions: (WeatherDay, ConditionType, TemperatureType) -> Unit,
    onOpenAlerts: (List<WeatherAlert>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val metricsState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    // The air quality card above the metrics is not focusable, so reveal it with the first row.
    val revealMetricsTop = Modifier.onFocusChanged {
        if (it.hasFocus) scope.launch { metricsState.animateScrollToItem(0) }
    }
    LaunchedEffect(weatherLocation.id) {
        gridState.scrollToItem(0)
        metricsState.scrollToItem(0)
    }

    val todayHours = remember(weatherLocation.hours) { weatherLocation.hours.take(24) }
    val selectedHour = if (selectedHourIndex > 0) {
        todayHours.getOrNull(selectedHourIndex)
    } else {
        null
    }
    val firstDay = weatherLocation.days.firstOrNull()
    var forecastLens by remember(weatherLocation.id) {
        mutableStateOf(ExpressiveForecastLens.Conditions)
    }
    val activeConditionType = when (forecastLens) {
        ExpressiveForecastLens.Conditions -> ConditionType.Conditions
        ExpressiveForecastLens.Precipitation -> ConditionType.Precipitation
        ExpressiveForecastLens.Wind -> ConditionType.Wind
    }
    val activeCondition = selectedHour?.weatherCondition ?: weatherLocation.currentCondition
    val isRaining = activeCondition in TV_RAINING_CONDITIONS
    val showSkyBackdrop = WeatherYouTheme.themeSettings.showWeatherAnimations

    val entranceRegistry = remember(weatherLocation.id) { ExpressiveEntranceRegistry() }
    var wasRefreshing by remember { mutableStateOf(false) }
    LaunchedEffect(isRefreshing) {
        if (wasRefreshing && !isRefreshing) entranceRegistry.settle()
        wasRefreshing = isRefreshing
    }

    CompositionLocalProvider(
        LocalIsRaining provides (isRaining && showSkyBackdrop),
        LocalExpressiveEntranceRegistry provides entranceRegistry,
    ) {
        Row(modifier = modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = gridState,
            verticalArrangement = Arrangement.spacedBy(WeatherYouSpacing.CardGap),
            horizontalArrangement = Arrangement.spacedBy(WeatherYouSpacing.CardGap),
            contentPadding = PaddingValues(
                start = WeatherYouSpacing.TvPane,
                end = WeatherYouSpacing.CardGap / 2,
                top = WeatherYouSpacing.TvPane,
                bottom = WeatherYouSpacing.TvPane,
            ),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            // 1. Hero Weather Stage
            item(span = { GridItemSpan(2) }, key = "tv_expressive_hero") {
                ExpressiveStaggeredEntrance(index = 0, animationKey = weatherLocation.id) {
                    ExpressiveHeroWeather(
                        weatherLocation = weatherLocation,
                        selectedHour = selectedHour,
                        isUpdating = isRefreshing,
                        onRefreshClick = onRefresh,
                        iconSize = 104.dp,
                    )
                }
            }

            // 2. Conditional Weather Alerts
            val alerts = weatherLocation.alerts
            if (alerts.isNotEmpty()) {
                item(span = { GridItemSpan(2) }, key = "tv_expressive_alerts") {
                    ExpressiveStaggeredEntrance(index = 1, animationKey = weatherLocation.id) {
                        ExpressiveWeatherAlertsCard(
                            alerts = alerts,
                            onClick = { onOpenAlerts(alerts) },
                            modifier = Modifier.tvExpressiveFocusRing(cornerRadius = 24.dp),
                        )
                    }
                }
            }

            // 3. Conditional Next-Hour Rain Wave
            val nextHourForecast = weatherLocation.nextHourForecast
            if (nextHourForecast != null && nextHourForecast.hasUpcomingPrecipitation()) {
                item(span = { GridItemSpan(2) }, key = "tv_expressive_next_hour_rain") {
                    ExpressiveStaggeredEntrance(index = 1, animationKey = weatherLocation.id) {
                        ExpressiveNextHourRainCard(
                            nextHourForecast = nextHourForecast,
                            onClick = {
                                firstDay?.let { today ->
                                    onOpenConditions(
                                        today,
                                        ConditionType.Precipitation,
                                        TemperatureType.Actual,
                                    )
                                }
                            },
                            modifier = Modifier.tvExpressiveFocusRing(),
                        )
                    }
                }
            }

            // 4. Synchronized Hourly Forecast (morphs full TV sky & hero on hour select)
            if (todayHours.isNotEmpty()) {
                item(span = { GridItemSpan(2) }, key = "tv_expressive_hourly") {
                    ExpressiveStaggeredEntrance(index = 2, animationKey = weatherLocation.id) {
                        ExpressiveHourlyForecastCard(
                            hoursList = todayHours,
                            selectedIndex = selectedHourIndex,
                            onHourSelected = onHourSelected,
                            lens = forecastLens,
                            onLensChange = { forecastLens = it },
                            onDetailsClick = {
                                firstDay?.let { today ->
                                    onOpenConditions(
                                        today,
                                        activeConditionType,
                                        TemperatureType.Actual,
                                    )
                                }
                            },
                        )
                    }
                }
            }

            // 5. Synchronized 10-Day Forecast
            if (weatherLocation.days.isNotEmpty()) {
                item(span = { GridItemSpan(2) }, key = "tv_expressive_ten_day") {
                    ExpressiveStaggeredEntrance(index = 3, animationKey = weatherLocation.id) {
                        ExpressiveTenDayForecastCard(
                            futureDaysList = weatherLocation.days,
                            minWeekTemperature = weatherLocation.minWeekTemperature,
                            maxWeekTemperature = weatherLocation.maxWeekTemperature,
                            lens = forecastLens,
                            onDayClick = { day ->
                                onOpenConditions(
                                    day,
                                    activeConditionType,
                                    TemperatureType.Actual,
                                )
                            },
                        )
                    }
                }
            }

        }

        // Metrics sit beside the forecast so the full TV width is used.
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = metricsState,
            verticalArrangement = Arrangement.spacedBy(WeatherYouSpacing.CardGap),
            horizontalArrangement = Arrangement.spacedBy(WeatherYouSpacing.CardGap),
            contentPadding = PaddingValues(
                start = WeatherYouSpacing.CardGap / 2,
                end = WeatherYouSpacing.TvPane,
                top = WeatherYouSpacing.TvPane,
                bottom = WeatherYouSpacing.TvPane,
            ),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            // 6. Optional Air Quality
            val airQuality = weatherLocation.airQuality
            if (airQuality != null) {
                item(span = { GridItemSpan(2) }, key = "tv_expressive_air_quality") {
                    ExpressiveStaggeredEntrance(index = 4, animationKey = weatherLocation.id) {
                        ExpressiveAirQualityCard(
                            airQuality = airQuality,
                            onClick = {
                                firstDay?.let {
                                    onOpenConditions(it, ConditionType.AirQuality, TemperatureType.Actual)
                                }
                            },
                            modifier = Modifier.tvExpressiveFocusRing(),
                        )
                    }
                }
            }

            // 7. Complete M3E Bento Metric Grid
            item(span = { GridItemSpan(1) }, key = "tv_metric_uv") {
                ExpressiveUvIndexCard(
                    uvIndex = weatherLocation.uvIndex,
                    onClick = {
                        firstDay?.let {
                            onOpenConditions(it, ConditionType.UvIndex, TemperatureType.Actual)
                        }
                    },
                    modifier = Modifier
                        .expressiveSectionMotion(0, weatherLocation.id, entranceKey = "metric_1")
                        .then(revealMetricsTop)
                        .tvExpressiveFocusRing(),
                )
            }

            item(span = { GridItemSpan(1) }, key = "tv_metric_wind") {
                ExpressiveWindCard(
                    windSpeed = weatherLocation.windSpeed,
                    windDirection = weatherLocation.windDirection,
                    windGust = weatherLocation.windGust,
                    onClick = {
                        firstDay?.let {
                            onOpenConditions(it, ConditionType.Wind, TemperatureType.Actual)
                        }
                    },
                    modifier = Modifier
                        .expressiveSectionMotion(1, weatherLocation.id, entranceKey = "metric_2")
                        .then(revealMetricsTop)
                        .tvExpressiveFocusRing(),
                )
            }

            item(span = { GridItemSpan(1) }, key = "tv_metric_sunrise_sunset") {
                ExpressiveSunriseSunsetCard(
                    sunrise = weatherLocation.sunrise,
                    sunset = weatherLocation.sunset,
                    currentTime = weatherLocation.timeZone.getDateTimeFromTimezone(),
                    onClick = {
                        firstDay?.let {
                            onOpenConditions(it, ConditionType.SunriseSunset, TemperatureType.Actual)
                        }
                    },
                    modifier = Modifier
                        .expressiveSectionMotion(0, weatherLocation.id, entranceKey = "metric_3")
                        .tvExpressiveFocusRing(),
                )
            }

            item(span = { GridItemSpan(1) }, key = "tv_metric_humidity") {
                ExpressiveHumidityCard(
                    humidity = weatherLocation.humidity,
                    dewPoint = weatherLocation.dewPoint,
                    onClick = {
                        firstDay?.let {
                            onOpenConditions(it, ConditionType.Humidity, TemperatureType.Actual)
                        }
                    },
                    modifier = Modifier
                        .expressiveSectionMotion(1, weatherLocation.id, entranceKey = "metric_4")
                        .tvExpressiveFocusRing(),
                )
            }

            item(span = { GridItemSpan(1) }, key = "tv_metric_pressure") {
                ExpressivePressureCard(
                    pressure = weatherLocation.pressure,
                    trend = weatherLocation.pressureTrend,
                    onClick = {
                        firstDay?.let {
                            onOpenConditions(it, ConditionType.Pressure, TemperatureType.Actual)
                        }
                    },
                    modifier = Modifier
                        .expressiveSectionMotion(0, weatherLocation.id, entranceKey = "metric_5")
                        .tvExpressiveFocusRing(),
                )
            }

            item(span = { GridItemSpan(1) }, key = "tv_metric_visibility") {
                ExpressiveVisibilityCard(
                    visibility = weatherLocation.visibility,
                    cloudCover = weatherLocation.cloudCover,
                    onClick = {
                        firstDay?.let {
                            onOpenConditions(it, ConditionType.Visibility, TemperatureType.Actual)
                        }
                    },
                    modifier = Modifier
                        .expressiveSectionMotion(1, weatherLocation.id, entranceKey = "metric_6")
                        .tvExpressiveFocusRing(),
                )
            }

            item(span = { GridItemSpan(1) }, key = "tv_metric_feels_like") {
                ExpressiveFeelsLikeCard(
                    actual = weatherLocation.currentWeather,
                    feelsLike = weatherLocation.feelsLike,
                    onClick = {
                        firstDay?.let {
                            onOpenConditions(it, ConditionType.Conditions, TemperatureType.FeelsLike)
                        }
                    },
                    modifier = Modifier
                        .expressiveSectionMotion(0, weatherLocation.id, entranceKey = "metric_7")
                        .tvExpressiveFocusRing(),
                )
            }

            item(span = { GridItemSpan(1) }, key = "tv_metric_precipitation") {
                ExpressivePrecipitationCard(
                    probability = weatherLocation.precipitationProbability,
                    amount = firstDay?.precipitationAmount ?: 0.0,
                    type = weatherLocation.precipitationType,
                    onClick = {
                        firstDay?.let {
                            onOpenConditions(it, ConditionType.Precipitation, TemperatureType.Actual)
                        }
                    },
                    modifier = Modifier
                        .expressiveSectionMotion(1, weatherLocation.id, entranceKey = "metric_8")
                        .tvExpressiveFocusRing(),
                )
            }

            item(span = { GridItemSpan(2) }, key = "tv_metric_moon") {
                ExpressiveMoonCard(
                    moonPhase = firstDay?.moonPhase ?: MoonPhase.Full,
                    moonrise = firstDay?.moonrise,
                    moonset = firstDay?.moonset,
                    onClick = {
                        firstDay?.let {
                            onOpenConditions(it, ConditionType.Moon, TemperatureType.Actual)
                        }
                    },
                    modifier = Modifier
                        .expressiveSectionMotion(0, weatherLocation.id, entranceKey = "metric_9")
                        .tvExpressiveFocusRing(),
                )
            }

            item(span = { GridItemSpan(2) }, key = "tv_metric_cloud_cover") {
                ExpressiveCloudCoverCard(
                    cloudCover = weatherLocation.cloudCover,
                    cloudCoverLow = weatherLocation.cloudCoverLow,
                    cloudCoverMid = weatherLocation.cloudCoverMid,
                    cloudCoverHigh = weatherLocation.cloudCoverHigh,
                    onClick = {
                        firstDay?.let {
                            onOpenConditions(it, ConditionType.CloudCover, TemperatureType.Actual)
                        }
                    },
                    modifier = Modifier.tvExpressiveFocusRing(),
                )
            }

            // 8. Apple Weather Attribution (D-pad focusable pill)
            item(span = { GridItemSpan(2) }, key = "tv_expressive_attribution") {
                Spacer(Modifier.height(4.dp))
                AppleWeatherAttribution()
            }
        }
        }
    }
}

/**
 * Elevates the focused Expressive bento card in z-order while letting [ExpressiveWeatherCard]'s
 * built-in M3E focus ring and spring scale handle the visual focus feedback without double borders.
 */
@Composable
private fun Modifier.tvExpressiveFocusRing(
    @Suppress("UNUSED_PARAMETER") cornerRadius: Dp = 28.dp,
): Modifier {
    var isFocused by remember { mutableStateOf(false) }
    return this
        .rememberedWhenFocused()
        .onFocusChanged { isFocused = it.hasFocus }
        .zIndex(if (isFocused) 1f else 0f)
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun TvWeatherDetailsScreen(
    weatherLocation: WeatherLocation,
    particleTick: Long,
    onExpandDay: (WeatherDay) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        containerColor = if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
            Color.Transparent
        } else {
            WeatherYouTheme.colorScheme.background
        },
        modifier = modifier,
    ) { paddingValues ->
        if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
            WeatherAnimationsBackground(
                weatherLocation = weatherLocation,
                particleTick = particleTick,
            )
        }
        TvWeatherLocationScreen(
            weatherLocation = weatherLocation,
            onExpandDay = onExpandDay,
        )
    }
}

@Composable
fun TvWeatherLocationScreen(
    weatherLocation: WeatherLocation,
    onExpandDay: (WeatherDay) -> Unit,
    modifier: Modifier = Modifier,
) {
    var is15DaysVisible by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Large),
    ) {
        item {
            Spacer(Modifier.height(4.dp))
        }
        item {
            TvCard(modifier = Modifier.padding(horizontal = WeatherYouSpacing.Large)) {
                CurrentWeatherContent(
                    weatherLocation = weatherLocation,
                )
            }
        }
        item {
            TvCard(
                modifier = Modifier
                    .focusable(enabled = false)
                    .focusProperties {
                        canFocus = false
                    }
                    .clickable(enabled = false, onClick = { })
                    .padding(horizontal = WeatherYouSpacing.Large)
            ) {
                HourlyForecastContent(
                    hoursList = weatherLocation.hours,
                    hourItemWrapper = { content ->
                        TvCard(
                            onClick = { },
                            colors = CardDefaults.colors(
                                containerColor = if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
                                    Color.Transparent
                                } else {
                                    WeatherYouTheme.colorScheme.secondaryContainer
                                },
                            ),
                            scale = CardDefaults.scale(
                                focusedScale = 1.005f,
                            ),
                        ) {
                            content()
                        }
                    }
                )
            }
        }
        item {
            TvCard(
                modifier = Modifier
                    .padding(horizontal = WeatherYouSpacing.Large)
                    .focusable(enabled = false)
                    .focusProperties {
                        canFocus = false
                    }
                    .clickable(enabled = false, onClick = { })
            ) {
                FutureDaysForecastContent(
                    futureDaysList = if (is15DaysVisible) {
                        weatherLocation.days
                    } else {
                        weatherLocation.days.take(7)
                    },
                    minWeekTemperature = weatherLocation.minWeekTemperature,
                    maxWeekTemperature = weatherLocation.maxWeekTemperature,
                    currentTemperature = weatherLocation.currentWeather,
                    isExpanded = is15DaysVisible,
                    onExpandedButtonClick = { is15DaysVisible = !is15DaysVisible },
                    dayItem = { index, day ->
                        var isDayExpanded by remember { mutableStateOf(false) }
                        Column {
                            WeatherYouDivider(Modifier.height(1.dp))
                            Surface(
                                onClick = {
                                    isDayExpanded = !isDayExpanded
                                },
                                scale = ClickableSurfaceDefaults.scale(
                                    focusedScale = 1.005f,
                                ),
                                colors = ClickableSurfaceDefaults.colors(
                                    focusedContainerColor = WeatherYouTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                    containerColor = if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
                                        md_theme_dark_secondaryContainer.copy(alpha = 0.4f)
                                    } else {
                                        WeatherYouTheme.colorScheme.secondaryContainer
                                    },
                                ),
                                glow = ClickableSurfaceDefaults.glow(
                                    focusedGlow = Glow(
                                        elevationColor = if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
                                            md_theme_dark_secondaryContainer.copy(alpha = 0.4f)
                                        } else {
                                            WeatherYouTheme.colorScheme.tertiary
                                        },
                                        elevation = 3.dp,
                                    )
                                ),
                                shape = ClickableSurfaceDefaults.shape(shape = RectangleShape),
                            ) {
                                DayContent(
                                    day = day,
                                    minWeekTemperature = weatherLocation.minWeekTemperature,
                                    maxWeekTemperature = weatherLocation.maxWeekTemperature,
                                    currentTemperature = day.temperature,
                                    index = index,
                                )
                            }
                            ExpandedCardContent(
                                day = day,
                                isExpanded = isDayExpanded,
                                hourItemWrapper = { content ->
                                    TvCard(
                                        onClick = { },
                                        colors = CardDefaults.colors(
                                            containerColor = if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
                                                Color.Transparent
                                            } else {
                                                WeatherYouTheme.colorScheme.secondaryContainer
                                            },
                                        ),
                                        scale = CardDefaults.scale(
                                            focusedScale = 1.005f,
                                        ),
                                    ) {
                                        content()
                                    }
                                }
                            )
                        }
                    },
                    expandButton = {
                        TvExpandButton(
                            isExpanded = is15DaysVisible,
                            contentDescription = stringResource(R.string.show_all_days_forecast),
                            onExpandButtonClick = {
                                is15DaysVisible = !is15DaysVisible
                            },
                        )
                    },
                    onExpandDay = onExpandDay,
                )
            }
        }
        item {
            Row {
                Column(Modifier.weight(1f)) {
                    TvCard(modifier = Modifier.padding(start = WeatherYouSpacing.Large, end = WeatherYouSpacing.Small)) {
                        FeelsLikeCardContent(
                            feelsLikeTemp = weatherLocation.feelsLike,
                            actualTemp = weatherLocation.currentWeather,
                        )
                    }
                }
                Column(Modifier.weight(1f)) {
                    TvCard(modifier = Modifier.padding(start = WeatherYouSpacing.Small, end = WeatherYouSpacing.Large)) {
                        WindCardContent(
                            windSpeed = weatherLocation.windSpeed,
                            windGustSpeed = weatherLocation.windGust,
                            windDirection = weatherLocation.windDirection,
                        )
                    }
                }
            }
        }
        item {
            Row {
                Column(Modifier.weight(1f)) {
                    TvCard(modifier = Modifier.padding(start = WeatherYouSpacing.Large, end = WeatherYouSpacing.Small)) {
                        VisibilityCardContent(
                            weatherLocation.visibility,
                        )
                    }
                }
                Column(Modifier.weight(1f)) {
                    TvCard(modifier = Modifier.padding(start = WeatherYouSpacing.Small, end = WeatherYouSpacing.Large)) {
                        UvIndexCardContent(weatherLocation.uvIndex)
                    }
                }
            }
        }
        item {
            Row {
                Column(Modifier.weight(1f)) {
                    TvCard(modifier = Modifier.padding(start = WeatherYouSpacing.Large, end = WeatherYouSpacing.Small)) {
                        HumidityCardContent(
                            weatherLocation.humidity,
                            weatherLocation.dewPoint,
                        )
                    }
                }
                Column(Modifier.weight(1f)) {
                    TvCard(modifier = Modifier.padding(start = WeatherYouSpacing.Small, end = WeatherYouSpacing.Large)) {
                        PressureCardContent(
                            pressure = weatherLocation.pressure,
                            trend = weatherLocation.pressureTrend,
                        )
                    }
                }
            }
        }
        item {
            TvCard(modifier = Modifier.padding(horizontal = WeatherYouSpacing.Large)) {
                SunriseSunsetCardContent(
                    sunrise = weatherLocation.sunrise,
                    sunset = weatherLocation.sunset,
                    currentTime = weatherLocation.timeZone.getDateTimeFromTimezone(),
                    isDaylight = weatherLocation.isDaylight,
                )
            }
            Spacer(Modifier.height(16.dp))
        }
        item {
            AppleWeatherAttribution()
        }
    }
}

@Composable
fun AppleWeatherAttribution(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isExpressiveSky = WeatherYouTheme.themeSettings.enableExpressiveUi &&
        WeatherYouTheme.themeSettings.showWeatherAnimations
    val accent = WeatherYouExpressiveTokens.accentColor()
    val attributionTextColor = if (isExpressiveSky) {
        WeatherYouExpressiveTokens.mutedContentColor()
    } else {
        WeatherYouTheme.colorScheme.onBackground
    }
    val pillContainer = if (isExpressiveSky) {
        Color(0x330C182E)
    } else {
        WeatherYouTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }
    val pillFocusedContainer = if (isExpressiveSky) {
        Color(0x660C182E)
    } else {
        WeatherYouTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = WeatherYouSpacing.Small),
    ) {
        Image(
            painter = painterResource(
                when {
                    WeatherYouTheme.themeSettings.showWeatherAnimations ->
                        com.rodrigmatrix.weatheryou.locationdetails.R.drawable.ic_apple_weather_light
                    WeatherYouTheme.isDarkTheme ->
                        com.rodrigmatrix.weatheryou.locationdetails.R.drawable.ic_apple_weather_light
                    else ->
                        com.rodrigmatrix.weatheryou.locationdetails.R.drawable.ic_apple_weather_dark
                },
            ),
            contentDescription = stringResource(R.string.apple_weather),
        )
        Spacer(Modifier.height(10.dp))
        Surface(
            onClick = {
                val uri = Uri.parse("https://developer.apple.com/weatherkit/data-source-attribution/")
                runCatching {
                    CustomTabsIntent.Builder().build().launchUrl(context, uri)
                }.onFailure {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    }
                }
            },
            shape = ClickableSurfaceDefaults.shape(shape = CircleShape),
            scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
            colors = ClickableSurfaceDefaults.colors(
                containerColor = pillContainer,
                contentColor = attributionTextColor,
                focusedContainerColor = pillFocusedContainer,
                focusedContentColor = WeatherYouExpressiveTokens.primaryContentColor(),
            ),
            border = ClickableSurfaceDefaults.border(
                border = Border(
                    border = BorderStroke(1.dp, WeatherYouExpressiveTokens.cardBorderColor()),
                    shape = CircleShape,
                ),
                focusedBorder = Border(
                    border = BorderStroke(2.dp, accent),
                    shape = CircleShape,
                ),
            ),
        ) {
            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.for_more_information))
                    append(" ")
                    withStyle(
                        style = SpanStyle(
                            textDecoration = TextDecoration.Underline,
                        ),
                    ) {
                        append(stringResource(R.string.visit_apple_weather))
                    }
                },
                style = WeatherYouTheme.typography.bodyMedium,
                color = attributionTextColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = WeatherYouSpacing.Large, vertical = WeatherYouSpacing.Small),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}
