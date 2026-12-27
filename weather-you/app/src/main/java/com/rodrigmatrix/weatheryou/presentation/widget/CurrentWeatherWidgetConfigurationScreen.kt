package com.rodrigmatrix.weatheryou.presentation.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.widgets.R as WidgetsR
import com.rodrigmatrix.weatheryou.components.WeatherIcon
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherList
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.extensions.getHourWithMinutesString
import com.rodrigmatrix.weatheryou.core.extensions.getTimeZoneHourAndMinutes
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.locationdetails.presentaion.details.SmallScreenTopAppBar
import com.rodrigmatrix.weatheryou.presentation.widget.CurrentWeatherWidgetConfigurationUiAction.OnConfigurationCompleted
import com.rodrigmatrix.weatheryou.widgets.weather.WeatherWidgets
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetShape
import com.rodrigmatrix.weatheryou.widgets.weather.ui.shapeBitmap
import org.koin.androidx.compose.koinViewModel

@ExperimentalMaterial3Api
@Composable
fun CurrentWeatherWidgetConfigurationScreen(
    widgetId: String,
    modifier: Modifier = Modifier,
    viewModel: CurrentWeatherWidgetConfigurationViewModel = koinViewModel(),
    onConfigurationCancelled: () -> Unit,
    onConfigurationComplete: (WidgetLook, WidgetShape?) -> Unit,
) {
    val uiState by viewModel.viewState.collectAsState()
    val context = LocalContext.current

    CurrentWeatherWidgetConfigurationScreen(
        uiState = uiState,
        onLocationClicked = viewModel::selectLocation,
        onLookClicked = viewModel::selectLook,
        onShapeClicked = viewModel::selectShape,
        onSaveClick = { viewModel.save(widgetId) },
        onCloseClick = onConfigurationCancelled,
        modifier = modifier,
    )
    BackHandler {
        onConfigurationCancelled()
    }
    LaunchedEffect(Unit) {
        viewModel.getLocations(widgetId)
        runCatching { WeatherWidgets.getLook(context, widgetId.toInt()) }.onSuccess(viewModel::selectLook)
        runCatching { WeatherWidgets.getShape(context, widgetId.toInt()) }.onSuccess(viewModel::selectShape)
    }
    LaunchedEffect(viewModel) {
        viewModel.viewEffect.collect { uiAction ->
            when (uiAction) {
                OnConfigurationCompleted -> {
                    with(viewModel.viewState.value) { onConfigurationComplete(look, shape) }
                }
            }
        }
    }
}

@ExperimentalMaterial3Api
@Composable
private fun CurrentWeatherWidgetConfigurationScreen(
    uiState: CurrentWeatherWidgetConfigurationUiState,
    onLocationClicked : (WeatherLocation) -> Unit,
    onLookClicked: (WidgetLook) -> Unit,
    onShapeClicked: (WidgetShape) -> Unit,
    onSaveClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SmallScreenTopAppBar(
            title = stringResource(R.string.widget_location),
            onCloseClick = onCloseClick,
            onDeleteButtonClick = { },
            onFullScreenModeChange = { },
            isFullScreenMode = false,
            showDeleteButton = false,
        )
        if (uiState.isLoading) {
            Loading()
        } else {
            CurrentWeatherWidgetConfigurationContent(
                locationsList = uiState.locationsList,
                selectedLocation = uiState.selectedLocation,
                look = uiState.look,
                onLocationClicked = onLocationClicked,
                onLookClicked = onLookClicked,
                shape = uiState.shape,
                onShapeClicked = onShapeClicked,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = onSaveClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .heightIn(min = 56.dp),
            ) {
                Text(stringResource(WidgetsR.string.widget_save), style = WeatherYouTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun Loading() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        CircularProgressIndicator(color = WeatherYouTheme.colorScheme.primary)
    }
}

@Composable
private fun CurrentWeatherWidgetConfigurationContent(
    locationsList: List<WeatherLocation>,
    selectedLocation: WeatherLocation?,
    look: WidgetLook,
    onLocationClicked : (WeatherLocation) -> Unit,
    onLookClicked: (WidgetLook) -> Unit,
    shape: WidgetShape?,
    onShapeClicked: (WidgetShape) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
        ) {
            if (shape != null) item { ShapePicker(shape, onShapeClicked) }
            item { LookPicker(look, onLookClicked) }
            item {
                Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionTitle(stringResource(WidgetsR.string.widget_city))
                    Text(
                        text = stringResource(R.string.weather_widget_disclaimer),
                        style = WeatherYouTheme.typography.bodyMedium,
                        color = WeatherYouTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(locationsList) { weatherLocation ->
                LocationRow(
                    weatherLocation = weatherLocation,
                    isSelectedLocation = weatherLocation.isSamePlace(selectedLocation),
                    onLocationClicked = onLocationClicked,
                )
            }
        }
    }
}

private fun WeatherLocation.isSamePlace(other: WeatherLocation?) =
    latitude == other?.latitude && longitude == other.longitude && isCurrentLocation == other.isCurrentLocation

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = WeatherYouTheme.typography.titleLarge, color = WeatherYouTheme.colorScheme.onSurface)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LookPicker(look: WidgetLook, onLookClicked: (WidgetLook) -> Unit) {
    Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(WidgetsR.string.widget_look))
        Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
            WidgetLook.entries.forEach { option ->
                ToggleButton(
                    checked = option == look,
                    onCheckedChange = { onLookClicked(option) },
                    shapes = when (option) {
                        WidgetLook.entries.first() -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        else -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .semantics { role = Role.RadioButton },
                ) {
                    Text(
                        stringResource(
                            when (option) {
                                WidgetLook.Sky -> WidgetsR.string.widget_look_sky
                                WidgetLook.Wallpaper -> WidgetsR.string.widget_look_wallpaper
                            },
                        ),
                    )
                }
            }
        }
        Text(
            stringResource(
                when (look) {
                    WidgetLook.Sky -> WidgetsR.string.widget_look_sky_description
                    WidgetLook.Wallpaper -> WidgetsR.string.widget_look_wallpaper_description
                },
            ),
            style = WeatherYouTheme.typography.bodyMedium,
            color = WeatherYouTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ShapePicker(shape: WidgetShape, onShapeClicked: (WidgetShape) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.padding(horizontal = 24.dp)) { SectionTitle(stringResource(WidgetsR.string.widget_shape_name)) }
        LazyRow(
            state = rememberLazyListState(initialFirstVisibleItemIndex = (shape.ordinal - 1).coerceAtLeast(0)),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 24.dp),
        ) {
            items(WidgetShape.entries) { option ->
                ShapeOption(option, isSelected = option == shape, onClick = { onShapeClicked(option) })
            }
        }
    }
}

@Composable
private fun ShapeOption(shape: WidgetShape, isSelected: Boolean, onClick: () -> Unit) {
    val colors = WeatherYouTheme.colorScheme
    val pixels = with(LocalDensity.current) { 56.dp.roundToPx() }
    val outline = remember(shape, pixels) { shapeBitmap(shape, pixels).asImageBitmap() }
    val label = stringResource(WidgetsR.string.widget_shape_number, shape.ordinal + 1)
    Surface(
        selected = isSelected,
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = if (isSelected) colors.primaryContainer else colors.surfaceContainerHigh,
        border = if (isSelected) BorderStroke(2.dp, colors.primary) else null,
        modifier = Modifier.semantics {
            role = Role.RadioButton
            contentDescription = label
        },
    ) {
        Image(
            bitmap = outline,
            contentDescription = null,
            colorFilter = ColorFilter.tint(if (isSelected) colors.primary else colors.onSurfaceVariant),
            modifier = Modifier
                .padding(12.dp)
                .size(56.dp),
        )
    }
}

@Composable
private fun LocationRow(
    weatherLocation: WeatherLocation,
    isSelectedLocation: Boolean,
    onLocationClicked : (WeatherLocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Surface(
        checked = isSelectedLocation,
        shape = RoundedCornerShape(24.dp),
        color = WeatherYouTheme.colorScheme.secondaryContainer,
        border = if (isSelectedLocation)
            BorderStroke(2.dp, WeatherYouTheme.colorScheme.primary)
        else null,
        onCheckedChange = { onLocationClicked(weatherLocation) },
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .padding(top = 10.dp, bottom = 10.dp)
                .fillMaxHeight()
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = weatherLocation.currentWeather.temperatureString(),
                    style = WeatherYouTheme.typography.headlineLarge,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp)
                )
                Text(
                    text = weatherLocation.timeZone.getTimeZoneHourAndMinutes(context).ifEmpty {
                        weatherLocation.currentTime.getHourWithMinutesString(context)
                    },
                    style = WeatherYouTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp)
                )
                Text(
                    text = weatherLocation.name,
                    style = WeatherYouTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp)
                )
            }
            Box(
                modifier = Modifier
                    .padding(start = 8.dp, end = 8.dp)
                    .height(100.dp),
            ) {
                WeatherIcon(
                    weatherCondition = weatherLocation.currentCondition,
                    isDaylight = weatherLocation.isDaylight,
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.Center)
                )
                if (weatherLocation.isCurrentLocation) {
                    Icon(
                        painter = painterResource(com.rodrigmatrix.weatheryou.components.R.drawable.ic_my_location),
                        tint = WeatherYouTheme.colorScheme.primary,
                        contentDescription = stringResource(R.string.current_location),
                        modifier = Modifier.align(Alignment.TopEnd)
                    )
                }
                if (isSelectedLocation) {
                    Surface(
                        color = WeatherYouTheme.colorScheme.secondary,
                        shape = CircleShape,
                        modifier = Modifier
                            .padding(end = 5.dp)
                            .size(24.dp)
                            .align(Alignment.BottomEnd)
                    ) {
                        Icon(
                            painter = painterResource(id = com.rodrigmatrix.weatheryou.R.drawable.ic_check),
                            tint = WeatherYouTheme.colorScheme.onSecondary,
                            contentDescription = null,
                            modifier = Modifier
                                .size(18.dp),
                        )
                    }
                }
            }
        }
    }
}


@ExperimentalMaterial3Api
@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(device = Devices.PIXEL_C)
@Composable
private fun CurrentWeatherWidgetConfigurationPreview() {
    WeatherYouTheme {
        CurrentWeatherWidgetConfigurationScreen(
            uiState = CurrentWeatherWidgetConfigurationUiState(
                locationsList = PreviewWeatherList,
                selectedLocation = PreviewWeatherList.first(),
            ),
            onLocationClicked = { },
            onLookClicked = { },
            onShapeClicked = { },
            onSaveClick = { },
            onCloseClick = { },
            modifier = Modifier.fillMaxSize()
        )
    }
}