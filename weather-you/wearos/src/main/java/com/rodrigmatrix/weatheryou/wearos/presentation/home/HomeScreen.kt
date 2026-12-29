package com.rodrigmatrix.weatheryou.wearos.presentation.home

import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.foundation.pager.PagerState
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.MultiplePermissionsState
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import com.rodrigmatrix.weatheryou.components.airquality.level
import com.rodrigmatrix.weatheryou.components.expressive.displayName
import com.rodrigmatrix.weatheryou.components.expressive.illuminationPercent
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.core.extensions.distanceString
import com.rodrigmatrix.weatheryou.core.extensions.precipitationString
import com.rodrigmatrix.weatheryou.core.extensions.getDayString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.pressureString
import com.rodrigmatrix.weatheryou.core.extensions.pressureUnitString
import com.rodrigmatrix.weatheryou.core.extensions.speedString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.extensions.windDirectionIndicator
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.AirQuality
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour as DomainWeatherHour
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WearMetricTile
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WearSkyBackground
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WeatherIcon
import com.rodrigmatrix.weatheryou.wearos.presentation.details.WearDetailSection
import com.rodrigmatrix.weatheryou.wearos.presentation.components.pager.PagerScreen
import com.rodrigmatrix.weatheryou.wearos.presentation.home.viewmodel.HomePage
import com.rodrigmatrix.weatheryou.wearos.presentation.home.viewmodel.HomeViewEffect
import com.rodrigmatrix.weatheryou.wearos.presentation.home.viewmodel.HomeViewModel
import com.rodrigmatrix.weatheryou.wearos.presentation.home.viewmodel.HomeViewState
import com.rodrigmatrix.weatheryou.wearos.presentation.navigation.WeatherYouNavigation
import com.rodrigmatrix.weatheryou.wearos.theme.LowestTemperatureColor
import com.rodrigmatrix.weatheryou.wearos.theme.MaxTemperatureColor
import com.rodrigmatrix.weatheryou.wearos.theme.WearAlertCardBorder
import com.rodrigmatrix.weatheryou.wearos.theme.WearAlertCardColor
import com.rodrigmatrix.weatheryou.wearos.theme.WearFrostedCardBorder
import com.rodrigmatrix.weatheryou.wearos.theme.WearFrostedCardColor
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
    backgroundLocationPermissionState: PermissionState = rememberPermissionState(
        permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            android.Manifest.permission.ACCESS_BACKGROUND_LOCATION
        } else {
            android.Manifest.permission.ACCESS_FINE_LOCATION
        },
        onPermissionResult = {},
    ),
    locationPermissionState: MultiplePermissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_COARSE_LOCATION,
            android.Manifest.permission.ACCESS_FINE_LOCATION,
        ),
        onPermissionsResult = {},
    ),
    particleTick: Long,
    navController: NavController,
) {
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(initialPage = 1) {
        viewState.pages.size
    }
    HomeScreen(
        viewState = viewState,
        locationPermissionState = locationPermissionState,
        pagerState = pagerState,
        particleTick = particleTick,
        onRefreshLocation = viewModel::fetchLocations,
        onAddLocationChipClicked = {
            navController.navigate(WeatherYouNavigation.AddLocation.route)
        },
        onSettingsChipClicked = {
            navController.navigate(WeatherYouNavigation.Settings.route)
        },
        onEditLocationsChipClicked = {
            navController.navigate(WeatherYouNavigation.EditLocations.route)
        },
        onOpenDetails = { location, section ->
            navController.navigate(WeatherYouNavigation.detailsRoute(location.id, section))
        },
    )

    LaunchedEffect(viewState.pageToOpen) {
        val page = viewState.pageToOpen ?: return@LaunchedEffect
        pagerState.scrollToPage(page)
        // Last, because clearing it restarts this effect.
        viewModel.onAddedLocationOpened()
    }
    LaunchedEffect(Unit) {
        viewModel.viewEffect.collect { viewEffect ->
            when (viewEffect) {
                is HomeViewEffect.ScrollPager -> {
                    if (viewEffect.page in viewState.pages.indices) {
                        pagerState.scrollToPage(viewEffect.page)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    viewState: HomeViewState,
    locationPermissionState: MultiplePermissionsState,
    pagerState: PagerState,
    particleTick: Long,
    onRefreshLocation: () -> Unit,
    onAddLocationChipClicked: () -> Unit,
    onSettingsChipClicked: () -> Unit,
    onEditLocationsChipClicked: () -> Unit,
    onOpenDetails: (WeatherLocation, WearDetailSection) -> Unit,
) {
    when {
        locationPermissionState.allPermissionsGranted.not() -> {
            RequestLocationPermission(locationPermissionState, onRefreshLocation)
        }
        viewState.isLoading -> {
            Loading()
        }
        viewState.error != null -> {
            Error(
                error = viewState.error,
                onRefreshLocation = onRefreshLocation,
            )
        }
        viewState.pages.isEmpty() -> {
            EmptyState(onAddLocationChipClicked = onAddLocationChipClicked)
        }
        else -> {
            PagerScreen(
                state = pagerState,
            ) { page ->
                val pageItem = viewState.pages.getOrNull(page) ?: return@PagerScreen
                when (pageItem) {
                    HomePage.EmptyState -> {
                        EmptyState(onAddLocationChipClicked = onAddLocationChipClicked)
                    }
                    HomePage.Settings -> {
                        HomeSettings(
                            onAddLocationChipClicked = onAddLocationChipClicked,
                            onSettingsChipClicked = onSettingsChipClicked,
                            onEditLocationsChipClicked = onEditLocationsChipClicked,
                            onRefreshClicked = onRefreshLocation,
                        )
                    }
                    is HomePage.Weather -> {
                        WeatherContent(
                            weatherLocation = pageItem.weatherLocation,
                            particleTick = particleTick,
                            onRefresh = onRefreshLocation,
                            onOpenDetails = { onOpenDetails(pageItem.weatherLocation, it) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeSettings(
    onAddLocationChipClicked: () -> Unit,
    onEditLocationsChipClicked: () -> Unit,
    onSettingsChipClicked: () -> Unit,
    onRefreshClicked: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()

    ScreenScaffold(
        scrollState = listState,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 32.dp),
        modifier = modifier.fillMaxSize(),
    ) { contentPadding ->
        TransformingLazyColumn(
            state = listState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                ListHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            item {
                Button(
                    onClick = onAddLocationChipClicked,
                    label = {
                        Text(
                            text = stringResource(R.string.watch_add_location),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.AddLocationAlt,
                            contentDescription = stringResource(R.string.watch_add_location),
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                    },
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                )
            }
            item {
                FilledTonalButton(
                    onClick = onEditLocationsChipClicked,
                    label = {
                        Text(
                            text = stringResource(R.string.watch_manage_locations),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.EditLocationAlt,
                            contentDescription = stringResource(R.string.watch_manage_locations),
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                    },
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                )
            }
            item {
                FilledTonalButton(
                    onClick = onSettingsChipClicked,
                    label = {
                        Text(
                            text = stringResource(R.string.watch_settings),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.watch_settings),
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                    },
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                )
            }
            item {
                FilledTonalButton(
                    onClick = onRefreshClicked,
                    label = {
                        Text(
                            text = stringResource(R.string.watch_refresh),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.watch_refresh),
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                        )
                    },
                    transformation = SurfaceTransformation(transformationSpec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                )
            }
        }
    }
}

@Composable
private fun Loading() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun Error(
    @StringRes error: Int,
    onRefreshLocation: () -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(
        scrollState = listState,
        contentPadding = PaddingValues(top = 28.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
        edgeButton = {
            EdgeButton(
                onClick = onRefreshLocation,
                buttonSize = EdgeButtonSize.Small,
            ) {
                Text(
                    text = stringResource(R.string.try_again),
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
                        .background(MaterialTheme.colorScheme.errorContainer),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            item {
                Text(
                    text = stringResource(error),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                )
            }
        }
    }
}

@Composable
fun EmptyState(
    modifier: Modifier = Modifier,
    onAddLocationChipClicked: () -> Unit = {},
) {
    val listState = rememberTransformingLazyColumnState()

    ScreenScaffold(
        scrollState = listState,
        contentPadding = PaddingValues(top = 28.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
        edgeButton = {
            EdgeButton(
                onClick = onAddLocationChipClicked,
                buttonSize = EdgeButtonSize.Small,
            ) {
                Text(
                    text = stringResource(R.string.watch_add),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        modifier = modifier.fillMaxSize(),
    ) { contentPadding ->
        TransformingLazyColumn(
            state = listState,
            contentPadding = contentPadding,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                WeatherIcon(
                    weatherCondition = WeatherCondition.MostlyClear,
                    isDaylight = true,
                    modifier = Modifier.size(44.dp),
                )
            }
            item {
                Text(
                    text = stringResource(R.string.watch_empty_locations),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                )
            }
        }
    }
}

@Composable
fun WeatherContent(
    weatherLocation: WeatherLocation,
    particleTick: Long,
    onRefresh: () -> Unit = {},
    onOpenDetails: (WearDetailSection) -> Unit = {},
) {
    val moonPhase = weatherLocation.days.firstOrNull()?.moonPhase ?: MoonPhase.Full
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()

    WearSkyBackground(weatherLocation) {
        ScreenScaffold(
            scrollState = listState,
            edgeButton = {
                EdgeButton(
                    onClick = onRefresh,
                    buttonSize = EdgeButtonSize.ExtraSmall,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.watch_refresh),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            },
            modifier = Modifier.fillMaxSize(),
        ) { _ ->
            TransformingLazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(top = 24.dp, bottom = 52.dp, start = 10.dp, end = 10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                // 1. Above-the-fold Hero Weather (unboxed; no transformedHeight to prevent text overlap while scrolling)
                item(key = "hero_${weatherLocation.id}") {
                    CurrentConditions(
                        weatherLocation = weatherLocation,
                    )
                }

                // 2. Conditional Weather Alerts Card
                if (weatherLocation.alerts.isNotEmpty()) {
                    item(key = "alerts_${weatherLocation.id}") {
                        WearAlertsCard(
                            onClick = { onOpenDetails(WearDetailSection.Alerts) },
                            alerts = weatherLocation.alerts,
                            transformation = SurfaceTransformation(transformationSpec),
                            modifier = Modifier
                                .fillMaxWidth()
                                .transformedHeight(this, transformationSpec),
                        )
                    }
                }

                // 3. Hourly Glance Card (next 4 upcoming hours)
                if (weatherLocation.hours.isNotEmpty()) {
                    item(key = "hourly_${weatherLocation.id}") {
                        WearHourlyGlanceCard(
                            onClick = { onOpenDetails(WearDetailSection.Hourly) },
                            hours = weatherLocation.hours.take(4),
                            transformation = SurfaceTransformation(transformationSpec),
                            modifier = Modifier
                                .fillMaxWidth()
                                .transformedHeight(this, transformationSpec),
                        )
                    }
                }

                // 4. 5-Day Forecast Card
                if (weatherLocation.days.isNotEmpty()) {
                    item(key = "forecast_${weatherLocation.id}") {
                        WearFiveDayForecastCard(
                            onClick = { onOpenDetails(WearDetailSection.Daily) },
                            days = weatherLocation.days.take(5),
                            minWeekTemp = weatherLocation.minWeekTemperature,
                            maxWeekTemp = weatherLocation.maxWeekTemperature,
                            transformation = SurfaceTransformation(transformationSpec),
                            modifier = Modifier
                                .fillMaxWidth()
                                .transformedHeight(this, transformationSpec),
                        )
                    }
                }

                // 5. Rain, wind, humidity and feels like
                item(key = "rain_wind_${weatherLocation.id}") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                    ) {
                        WearMetricTile(
                            icon = WearDetailSection.Precipitation.icon,
                            label = stringResource(WearDetailSection.Precipitation.title),
                            value = weatherLocation.precipitationProbability.percentageString(),
                            caption = weatherLocation.days.firstOrNull()?.precipitationAmount
                                ?.precipitationString(weatherLocation.precipitationType).orEmpty(),
                            onClick = { onOpenDetails(WearDetailSection.Precipitation) },
                            transformation = SurfaceTransformation(transformationSpec),
                            iconColor = WeatherYouExpressiveTokens.RainBlue,
                            modifier = Modifier.weight(1f),
                        )
                        WearMetricTile(
                            icon = WearDetailSection.Wind.icon,
                            label = stringResource(WearDetailSection.Wind.title),
                            value = weatherLocation.windSpeed.speedString(),
                            caption = weatherLocation.windDirection.windDirectionIndicator(),
                            onClick = { onOpenDetails(WearDetailSection.Wind) },
                            transformation = SurfaceTransformation(transformationSpec),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                item(key = "humidity_feels_${weatherLocation.id}") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                    ) {
                        WearMetricTile(
                            icon = WearDetailSection.Humidity.icon,
                            label = stringResource(WearDetailSection.Humidity.title),
                            value = weatherLocation.humidity.percentageString(),
                            caption = stringResource(R.string.watch_dew_point_short, weatherLocation.dewPoint.temperatureString()),
                            onClick = { onOpenDetails(WearDetailSection.Humidity) },
                            transformation = SurfaceTransformation(transformationSpec),
                            iconColor = WeatherYouExpressiveTokens.RainBlue,
                            modifier = Modifier.weight(1f),
                        )
                        WearMetricTile(
                            icon = WearDetailSection.FeelsLike.icon,
                            label = stringResource(WearDetailSection.FeelsLike.title),
                            value = weatherLocation.feelsLike.temperatureString(),
                            caption = stringResource(DomainR.string.actual_temperature, weatherLocation.currentWeather.temperatureString()),
                            onClick = { onOpenDetails(WearDetailSection.FeelsLike) },
                            transformation = SurfaceTransformation(transformationSpec),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // 6. UV Index Card
                item(key = "uv_${weatherLocation.id}") {
                    UvIndex(
                        onClick = { onOpenDetails(WearDetailSection.UvIndex) },
                        uvIndex = weatherLocation.uvIndex,
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                    )
                }

                // 6b. Clouds and visibility
                item(key = "clouds_visibility_${weatherLocation.id}") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                    ) {
                        WearMetricTile(
                            icon = WearDetailSection.CloudCover.icon,
                            label = stringResource(WearDetailSection.CloudCover.title),
                            value = weatherLocation.cloudCover.percentageString(),
                            caption = stringResource(
                                weatherLocation.currentCondition.getString(weatherLocation.isDaylight),
                            ),
                            onClick = { onOpenDetails(WearDetailSection.CloudCover) },
                            transformation = SurfaceTransformation(transformationSpec),
                            modifier = Modifier.weight(1f),
                        )
                        WearMetricTile(
                            icon = WearDetailSection.Visibility.icon,
                            label = stringResource(WearDetailSection.Visibility.title),
                            value = weatherLocation.visibility.distanceString(),
                            caption = stringResource(R.string.watch_current),
                            onClick = { onOpenDetails(WearDetailSection.Visibility) },
                            transformation = SurfaceTransformation(transformationSpec),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // 7. Sunrise & Sunset Card
                item(key = "sun_${weatherLocation.id}") {
                    SunriseSunset(
                        onClick = { onOpenDetails(WearDetailSection.Sun) },
                        sunrise = weatherLocation.sunrise,
                        sunset = weatherLocation.sunset,
                        currentTime = weatherLocation.currentTime,
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                    )
                }

                // 8. Conditional Air Quality Card
                weatherLocation.airQuality?.let { aqi ->
                    item(key = "aqi_${weatherLocation.id}") {
                        WearAirQualityCard(
                            onClick = { onOpenDetails(WearDetailSection.AirQuality) },
                            airQuality = aqi,
                            transformation = SurfaceTransformation(transformationSpec),
                            modifier = Modifier
                                .fillMaxWidth()
                                .transformedHeight(this, transformationSpec),
                        )
                    }
                }

                // 9. Pressure and moon
                item(key = "pressure_moon_${weatherLocation.id}") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                    ) {
                        WearMetricTile(
                            icon = WearDetailSection.Pressure.icon,
                            label = stringResource(WearDetailSection.Pressure.title),
                            value = weatherLocation.pressure.pressureString(),
                            caption = weatherLocation.pressure.pressureUnitString(),
                            onClick = { onOpenDetails(WearDetailSection.Pressure) },
                            transformation = SurfaceTransformation(transformationSpec),
                            modifier = Modifier.weight(1f),
                        )
                        WearMetricTile(
                            icon = WearDetailSection.Moon.icon,
                            label = stringResource(WearDetailSection.Moon.title),
                            value = "${moonPhase.illuminationPercent()}%",
                            caption = moonPhase.displayName(),
                            onClick = { onOpenDetails(WearDetailSection.Moon) },
                            transformation = SurfaceTransformation(transformationSpec),
                            iconColor = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WearAlertsCard(
    alerts: List<WeatherAlert>,
    transformation: SurfaceTransformation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstAlert = alerts.first()
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = WearAlertCardColor,
            contentColor = Color(0xFFFFDAD8),
        ),
        border = BorderStroke(1.dp, WearAlertCardBorder),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        transformation = transformation,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = stringResource(DomainR.string.weather_alerts),
                    tint = Color(0xFFF2B8B5),
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = stringResource(DomainR.string.weather_alerts),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFF2B8B5),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (alerts.size > 1) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x55F2B8B5))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "+${alerts.size - 1}",
                        color = Color(0xFFFFDAD8),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = firstAlert.description,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WearHourlyGlanceCard(
    hours: List<DomainWeatherHour>,
    transformation: SurfaceTransformation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSkyActive = WeatherYouAppState.appSettings.enableWeatherAnimations
    val primaryColor = if (isSkyActive) Color.White else MaterialTheme.colorScheme.onSurface
    val mutedColor = if (isSkyActive) {
        WeatherYouExpressiveTokens.SkyMutedText
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isSkyActive) WearFrostedCardColor else MaterialTheme.colorScheme.surfaceContainer,
            contentColor = primaryColor,
        ),
        border = if (isSkyActive) BorderStroke(1.dp, WearFrostedCardBorder) else null,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        transformation = transformation,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.watch_hourly),
                style = MaterialTheme.typography.labelSmall,
                color = mutedColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            hours.forEach { hour ->
                WeatherHour(
                    weatherHour = hour,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun WearFiveDayForecastCard(
    days: List<WeatherDay>,
    minWeekTemp: Double,
    maxWeekTemp: Double,
    transformation: SurfaceTransformation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSkyActive = WeatherYouAppState.appSettings.enableWeatherAnimations
    val primaryColor = if (isSkyActive) Color.White else MaterialTheme.colorScheme.onSurface
    val mutedColor = if (isSkyActive) {
        WeatherYouExpressiveTokens.SkyMutedText
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val trackColor = if (isSkyActive) {
        WeatherYouExpressiveTokens.SkyTrack
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val weekMin = minOf(minWeekTemp, days.minOfOrNull { it.minTemperature } ?: minWeekTemp)
    val weekMax = maxOf(maxWeekTemp, days.maxOfOrNull { it.maxTemperature } ?: maxWeekTemp)
    val weekSpan = (weekMax - weekMin).coerceAtLeast(1.0)

    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isSkyActive) WearFrostedCardColor else MaterialTheme.colorScheme.surfaceContainer,
            contentColor = primaryColor,
        ),
        border = if (isSkyActive) BorderStroke(1.dp, WearFrostedCardBorder) else null,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        transformation = transformation,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.watch_forecast_5day),
                style = MaterialTheme.typography.labelSmall,
                color = mutedColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            days.forEachIndexed { index, day ->
                val dayLabel = if (index == 0) {
                    stringResource(DomainR.string.today)
                } else {
                    day.dateTime.getDayString()
                }
                val startFrac = ((day.minTemperature - weekMin) / weekSpan).toFloat().coerceIn(0f, 0.85f)
                val endFrac = ((day.maxTemperature - weekMin) / weekSpan).toFloat().coerceIn(startFrac + 0.12f, 1f)

                val reveal = rememberWearReveal(day.dateTime, index)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = dayLabel,
                        color = primaryColor,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(34.dp),
                    )
                    WeatherIcon(
                        weatherCondition = day.weatherCondition,
                        isDaylight = true,
                        alwaysStatic = true,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = day.minTemperature.temperatureString(),
                        color = mutedColor,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            fontFeatureSettings = "tnum",
                        ),
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.width(24.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp),
                    ) {
                        val cy = size.height / 2f
                        val stroke = 4.dp.toPx()
                        val pad = stroke / 2f
                        val span = (size.width - pad * 2f).coerceAtLeast(1f)
                        drawLine(
                            color = trackColor,
                            start = Offset(pad, cy),
                            end = Offset(size.width - pad, cy),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    LowestTemperatureColor,
                                    WeatherYouExpressiveTokens.SolarAmber,
                                    MaxTemperatureColor,
                                ),
                            ),
                            start = Offset(pad + startFrac * span, cy),
                            end = Offset(pad + (startFrac + (endFrac - startFrac) * reveal.value).coerceIn(0f, 1f) * span, cy),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round,
                        )
                    }
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = day.maxTemperature.temperatureString(),
                        color = primaryColor,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFeatureSettings = "tnum",
                        ),
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.width(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WearAirQualityCard(
    airQuality: AirQuality,
    transformation: SurfaceTransformation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSkyActive = WeatherYouAppState.appSettings.enableWeatherAnimations
    val primaryColor = if (isSkyActive) Color.White else MaterialTheme.colorScheme.onSurface
    val mutedColor = if (isSkyActive) {
        WeatherYouExpressiveTokens.SkyMutedText
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val categoryLabel = stringResource(airQuality.level.title)
    val badgeColor = airQuality.level.color
    val reveal = rememberWearReveal(airQuality.usEpaIndex)
    val markerFraction = ((airQuality.usEpaIndex - 1).coerceIn(0, 5) / 5f).coerceIn(0.04f, 0.96f)

    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isSkyActive) WearFrostedCardColor else MaterialTheme.colorScheme.surfaceContainer,
            contentColor = primaryColor,
        ),
        border = if (isSkyActive) BorderStroke(1.dp, WearFrostedCardBorder) else null,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        transformation = transformation,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Air,
                    contentDescription = stringResource(DomainR.string.air_quality),
                    tint = badgeColor,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = stringResource(DomainR.string.air_quality),
                    style = MaterialTheme.typography.labelSmall,
                    color = mutedColor,
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.22f))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "EPA ${airQuality.usEpaIndex}",
                    color = badgeColor,
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = categoryLabel,
            color = primaryColor,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp),
        ) {
            val stroke = 5.dp.toPx()
            val cy = size.height / 2f
            val pad = stroke / 2f
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF4ADE80),
                        Color(0xFFFACC15),
                        Color(0xFFFB923C),
                        Color(0xFFF87171),
                        Color(0xFFC084FC),
                        Color(0xFF991B1B),
                    ),
                ),
                start = Offset(pad, cy),
                end = Offset(size.width - pad, cy),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            val dotX = pad + (markerFraction * reveal.value).coerceIn(0f, 1f) * (size.width - pad * 2f)
            drawCircle(
                color = Color.White,
                radius = 3.5.dp.toPx(),
                center = Offset(dotX, cy),
            )
        }
    }
}
