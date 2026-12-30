@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.rodrigmatrix.weatheryou.presentation.widget

import android.appwidget.AppWidgetManager
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.expressive.ExpressivePressGroupState
import com.rodrigmatrix.weatheryou.components.expressive.expressivePressGrow
import com.rodrigmatrix.weatheryou.components.expressive.expressivePressWidth
import com.rodrigmatrix.weatheryou.components.expressive.rememberExpressivePressGroupState
import com.rodrigmatrix.weatheryou.components.extensions.getGradientList
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingForecast
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherList
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.presentation.widget.CurrentWeatherWidgetConfigurationUiAction.OnConfigurationCompleted
import com.rodrigmatrix.weatheryou.widgets.weather.ShapeStyle
import com.rodrigmatrix.weatheryou.widgets.weather.WeatherWidgets
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetLook
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetPreview
import com.rodrigmatrix.weatheryou.widgets.weather.WidgetShape
import com.rodrigmatrix.weatheryou.widgets.weather.ui.shapeBitmap
import org.koin.androidx.compose.koinViewModel
import com.rodrigmatrix.weatheryou.components.R as ComponentsR
import com.rodrigmatrix.weatheryou.widgets.R as WidgetsR

private val ShapePreviewHeight = 212.dp

/** Other widgets can be as wide as the screen, so they start below the back button. */
private val WidePreviewHeight = 244.dp
private val BelowBackButton = 64.dp
private val PreviewCorner = 32.dp
private val SaveHeight = 60.dp
private val WidePage = 520.dp

@Composable
fun CurrentWeatherWidgetConfigurationScreen(
    widgetId: String,
    modifier: Modifier = Modifier,
    viewModel: CurrentWeatherWidgetConfigurationViewModel = koinViewModel(),
    onConfigurationCancelled: () -> Unit,
    onConfigurationComplete: (WidgetLook, ShapeStyle?) -> Unit,
) {
    val uiState by viewModel.viewState.collectAsState()
    val context = LocalContext.current

    CurrentWeatherWidgetConfigurationScreen(
        widgetId = widgetId.toIntOrNull() ?: AppWidgetManager.INVALID_APPWIDGET_ID,
        uiState = uiState,
        onLocationClicked = viewModel::selectLocation,
        onLookClicked = viewModel::selectLook,
        onShapeStyleChanged = viewModel::selectShapeStyle,
        onSaveClick = { viewModel.save(widgetId, WeatherWidgets.kind(context, widgetId.toInt())) },
        onCloseClick = onConfigurationCancelled,
        modifier = modifier,
    )
    BackHandler {
        onConfigurationCancelled()
    }
    LaunchedEffect(Unit) {
        if (!viewModel.start(widgetId)) return@LaunchedEffect
        runCatching { if (WeatherWidgets.isSetUp(context, widgetId.toInt())) viewModel.onEditing() }
        runCatching { WeatherWidgets.getLook(context, widgetId.toInt()) }.onSuccess(viewModel::selectLook)
        runCatching { WeatherWidgets.getShapeStyle(context, widgetId.toInt()) }.onSuccess(viewModel::selectShapeStyle)
    }
    LaunchedEffect(viewModel) {
        viewModel.viewEffect.collect { uiAction ->
            when (uiAction) {
                OnConfigurationCompleted -> {
                    with(viewModel.viewState.value) { onConfigurationComplete(look, shapeStyle) }
                }
            }
        }
    }
}

/** The widget on the real wallpaper, which the window shows wherever this page draws nothing. */
@Composable
private fun CurrentWeatherWidgetConfigurationScreen(
    widgetId: Int,
    uiState: CurrentWeatherWidgetConfigurationUiState,
    onLocationClicked: (WeatherLocation) -> Unit,
    onLookClicked: (WidgetLook) -> Unit,
    onShapeStyleChanged: (ShapeStyle) -> Unit,
    onSaveClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = WeatherYouTheme.colorScheme.background
    BoxWithConstraints(modifier.fillMaxSize()) {
        val isSideBySide = maxWidth > maxHeight && maxWidth >= WidePage
        val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val previewHeight = if (uiState.shapeStyle != null) ShapePreviewHeight else WidePreviewHeight
        val headerHeight = statusBar + previewHeight.coerceIn(140.dp, (maxHeight * 0.45f).coerceAtLeast(140.dp))
        val page = @Composable { top: Dp ->
            Settings(uiState, top, onLocationClicked, onLookClicked, onShapeStyleChanged, onSaveClick)
        }
        val header = @Composable { headerModifier: Modifier ->
            Header(widgetId, uiState, onCloseClick, headerModifier)
        }
        if (isSideBySide) {
            // The page starts below the status bar, whose icons are always white here.
            Row(Modifier.fillMaxSize().background(HeaderShade)) {
                header(Modifier.weight(0.45f).fillMaxHeight().navigationBarsPadding())
                Box(
                    Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        .padding(top = statusBar)
                        .clip(RoundedCornerShape(topStart = PreviewCorner))
                        .background(background),
                ) { page(0.dp) }
            }
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(BelowHeader(headerHeight, PreviewCorner))
                    .background(background),
            ) { page(headerHeight) }
            header(Modifier.fillMaxWidth().height(headerHeight).background(HeaderShade))
        }
    }
}

/** Keeps the white status bar icons readable on a bright wallpaper. */
private val HeaderShade = Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.38f), 0.45f to Color.Transparent)

/** Everything below a header with round lower corners, so the list slides under the header's edge. */
private data class BelowHeader(val height: Dp, val corner: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
        val radius = corner.toPx()
        val header = Path().apply {
            addRoundRect(RoundRect(Rect(0f, -radius, size.width, height.toPx()), CornerRadius(radius)))
        }
        val page = Path().apply { addRect(Rect(0f, 0f, size.width, size.height)) }
        Outline.Generic(Path.combine(PathOperation.Difference, page, header))
    }
}

@Composable
private fun Header(
    widgetId: Int,
    uiState: CurrentWeatherWidgetConfigurationUiState,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        Box(Modifier.fillMaxSize().padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())) {
            // Without a city there is no weather yet, but people can still see what a shape looks like.
            val sample = OnboardingForecast.location.copy(name = stringResource(WidgetsR.string.widget_city))
            val shown = uiState.selectedLocation ?: sample.takeIf { uiState.shapeStyle != null && !uiState.isLoading }
            shown?.let { location ->
                WidgetPreview(
                    appWidgetId = widgetId,
                    weather = location,
                    look = uiState.look,
                    shapeStyle = uiState.shapeStyle,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .padding(top = if (uiState.shapeStyle != null) 12.dp else BelowBackButton, bottom = 24.dp),
                )
            }
            val backInteraction = remember { MutableInteractionSource() }
            FilledTonalIconButton(
                onClick = onCloseClick,
                shapes = IconButtonDefaults.shapes(),
                interactionSource = backInteraction,
                modifier = Modifier
                    .padding(start = 16.dp, top = 8.dp)
                    .size(48.dp)
                    .expressivePressGrow(backInteraction, grow = 0.14f),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back))
            }
        }
    }
}

@Composable
private fun Settings(
    uiState: CurrentWeatherWidgetConfigurationUiState,
    top: Dp,
    onLocationClicked: (WeatherLocation) -> Unit,
    onLookClicked: (WidgetLook) -> Unit,
    onShapeStyleChanged: (ShapeStyle) -> Unit,
    onSaveClick: () -> Unit,
) {
    if (uiState.isLoading) {
        Box(Modifier.fillMaxSize().padding(top = top), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = WeatherYouTheme.colorScheme.primary)
        }
        return
    }
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val background = WeatherYouTheme.colorScheme.background
    val locations = uiState.locationsList
    val cityPress = rememberExpressivePressGroupState()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= WidePage) 7 else 5
        val side = ((maxWidth - 640.dp) / 2).coerceAtLeast(16.dp)
        LazyColumn(
            contentPadding = PaddingValues(start = side, end = side, top = top, bottom = bottom + SaveHeight + 40.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // The shapes fill a whole screen, so the short choices come before them.
            item {
                SectionTitle(stringResource(WidgetsR.string.widget_look))
                LookPicker(uiState.look, uiState.selectedLocation, onLookClicked)
            }
            uiState.shapeStyle?.let { style ->
                item {
                    CityNameSwitch(style.showsCity, onChange = { onShapeStyleChanged(style.copy(showsCity = it)) })
                }
                item {
                    SectionTitle(stringResource(WidgetsR.string.widget_shape_name))
                    ShapeGrid(style.shape, columns, onShapeClicked = { onShapeStyleChanged(style.copy(shape = it)) })
                }
            }
            item {
                SectionTitle(stringResource(WidgetsR.string.widget_city))
                if (locations.isEmpty()) {
                    Text(
                        text = stringResource(R.string.weather_widget_disclaimer),
                        style = WeatherYouTheme.typography.bodyMedium,
                        color = WeatherYouTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }
            itemsIndexed(locations) { index, location ->
                LocationRow(
                    location = location,
                    isSelected = location.isSamePlace(uiState.selectedLocation),
                    isFirst = index == 0,
                    isLast = index == locations.lastIndex,
                    index = index,
                    pressGroup = cityPress,
                    onClick = { onLocationClicked(location) },
                )
            }
        }
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(0f to background.copy(alpha = 0f), 0.5f to background))
                .padding(start = side, end = side, top = 24.dp, bottom = bottom + 12.dp),
        ) {
            val saveInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = onSaveClick,
                shapes = ButtonDefaults.shapes(),
                interactionSource = saveInteraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = SaveHeight)
                    .expressivePressGrow(saveInteraction, grow = 0.04f),
            ) {
                Text(stringResource(WidgetsR.string.widget_save), style = WeatherYouTheme.typography.titleMedium)
            }
        }
    }
}

private fun WeatherLocation.isSamePlace(other: WeatherLocation?) =
    latitude == other?.latitude && longitude == other.longitude && isCurrentLocation == other.isCurrentLocation

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = WeatherYouTheme.typography.titleMedium,
        color = WeatherYouTheme.colorScheme.primary,
        modifier = Modifier
            .padding(start = 4.dp, top = 24.dp, bottom = 12.dp)
            .semantics { heading() },
    )
}

@Composable
private fun CityNameSwitch(isOn: Boolean, onChange: (Boolean) -> Unit) {
    val colors = WeatherYouTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        checked = isOn,
        onCheckedChange = onChange,
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainer,
        contentColor = colors.onSurface,
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .expressivePressGrow(interactionSource, grow = 0.03f)
            .semantics { role = Role.Switch },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.heightIn(min = 68.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text(
                text = stringResource(WidgetsR.string.widget_show_city),
                style = WeatherYouTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Switch(checked = isOn, onCheckedChange = null, interactionSource = interactionSource)
        }
    }
}

@Composable
private fun ShapeGrid(shape: WidgetShape, columns: Int, onShapeClicked: (WidgetShape) -> Unit) {
    val pressGroup = rememberExpressivePressGroupState()
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WidgetShape.entries.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { option ->
                    ShapeOption(
                        shape = option,
                        isSelected = option == shape,
                        pressGroup = pressGroup,
                        columns = columns,
                        onClick = { onShapeClicked(option) },
                        modifier = Modifier.weight(1f).aspectRatio(1f),
                    )
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ShapeOption(
    shape: WidgetShape,
    isSelected: Boolean,
    pressGroup: ExpressivePressGroupState,
    columns: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val index = shape.ordinal
    pressGroup.TrackPress(index, interactionSource)
    val neighbours = remember(index, columns) {
        listOfNotNull(
            (index - 1).takeIf { index % columns > 0 },
            (index + 1).takeIf { it % columns > 0 },
            index - columns,
            index + columns,
        )
    }
    val colors = WeatherYouTheme.colorScheme
    val pixels = with(LocalDensity.current) { 48.dp.roundToPx() }
    val outline = remember(shape, pixels) { shapeBitmap(shape, pixels).asImageBitmap() }
    val label = stringResource(WidgetsR.string.widget_shape_number, shape.ordinal + 1)
    val corner by animateIntAsState(
        targetValue = if (isSelected) 50 else 30,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "shapeCorner",
    )
    val container by animateColorAsState(
        targetValue = if (isSelected) colors.primary else colors.surfaceContainer,
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "shapeColor",
    )
    Surface(
        selected = isSelected,
        onClick = onClick,
        shape = RoundedCornerShape(corner.coerceIn(0, 50)),
        color = container,
        interactionSource = interactionSource,
        modifier = modifier
            .expressivePressGrow(pressGroup, index, neighbours, grow = 0.12f)
            .semantics {
                role = Role.RadioButton
                contentDescription = label
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Image(
                bitmap = outline,
                contentDescription = null,
                colorFilter = ColorFilter.tint(if (isSelected) colors.onPrimary else colors.onSurfaceVariant),
                modifier = Modifier
                    .fillMaxSize(0.62f)
                    .expressivePressGrow(pressGroup, index, emptyList(), grow = 0.12f),
            )
        }
    }
}

@Composable
private fun LookPicker(look: WidgetLook, location: WeatherLocation?, onLookClicked: (WidgetLook) -> Unit) {
    val sky = location?.getGradientList() ?: PreviewSky
    val wallpaper = colorResource(WidgetsR.color.widget_background)
    val pressGroup = rememberExpressivePressGroupState()
    BoxWithConstraints {
        val gap = 8.dp
        val count = WidgetLook.entries.size
        val width = (maxWidth - gap * (count - 1)) / count
        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            WidgetLook.entries.forEachIndexed { index, option ->
                val isSky = option == WidgetLook.Sky
                val interactionSource = remember { MutableInteractionSource() }
                pressGroup.TrackPress(index, interactionSource)
                LookOption(
                    label = stringResource(if (isSky) WidgetsR.string.widget_look_sky else WidgetsR.string.widget_look_wallpaper),
                    background = Brush.verticalGradient(if (isSky) sky else listOf(wallpaper, wallpaper)),
                    content = if (isSky) Color.White else colorResource(WidgetsR.color.widget_content),
                    isSelected = option == look,
                    interactionSource = interactionSource,
                    onClick = { onLookClicked(option) },
                    // The pressed one takes width from the other one.
                    modifier = Modifier.expressivePressWidth(pressGroup, index, count, expand = 20.dp, baseWidth = width),
                )
            }
        }
    }
}

private val PreviewSky = listOf(Color(0xFF24589C), Color(0xFF629FD8))

@Composable
private fun LookOption(
    label: String,
    background: Brush,
    content: Color,
    isSelected: Boolean,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val corner by animateDpAsState(
        targetValue = if (isSelected) 32.dp else 20.dp,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "lookCorner",
    )
    // The gap between the ring and the color keeps the choice visible on any wallpaper color.
    val gap by animateDpAsState(
        targetValue = if (isSelected) 6.dp else 0.dp,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "lookGap",
    )
    val inset = gap.coerceAtLeast(0.dp)
    Surface(
        selected = isSelected,
        onClick = onClick,
        shape = RoundedCornerShape(corner),
        color = Color.Transparent,
        contentColor = content,
        border = if (isSelected) BorderStroke(3.dp, WeatherYouTheme.colorScheme.primary) else null,
        interactionSource = interactionSource,
        modifier = modifier.semantics { role = Role.RadioButton },
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 92.dp)
                .padding(inset)
                .clip(RoundedCornerShape((corner - inset).coerceAtLeast(0.dp)))
                .background(background)
                .padding(16.dp - inset.coerceAtMost(16.dp)),
        ) {
            Text(
                text = label,
                style = WeatherYouTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart),
            )
            if (isSelected) Icon(Icons.Rounded.Check, null, Modifier.align(Alignment.TopEnd).size(20.dp))
        }
    }
}

@Composable
private fun LocationRow(
    location: WeatherLocation,
    isSelected: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    index: Int,
    pressGroup: ExpressivePressGroupState,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    pressGroup.TrackPress(index, interactionSource)
    val colors = WeatherYouTheme.colorScheme
    val top by animateDpAsState(
        targetValue = if (isSelected) 34.dp else if (isFirst) 24.dp else 6.dp,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "cityTop",
    )
    val bottom by animateDpAsState(
        targetValue = if (isSelected) 34.dp else if (isLast) 24.dp else 6.dp,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "cityBottom",
    )
    val container by animateColorAsState(
        targetValue = if (isSelected) colors.secondaryContainer else colors.surfaceContainer,
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "cityColor",
    )
    val topCorner = top.coerceAtLeast(0.dp)
    val bottomCorner = bottom.coerceAtLeast(0.dp)
    Surface(
        selected = isSelected,
        onClick = onClick,
        shape = RoundedCornerShape(topCorner, topCorner, bottomCorner, bottomCorner),
        color = container,
        contentColor = if (isSelected) colors.onSecondaryContainer else colors.onSurface,
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 3.dp)
            .expressivePressGrow(pressGroup, index, listOf(index - 1, index + 1), grow = 0.03f)
            .semantics { role = Role.RadioButton },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.heightIn(min = 68.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            if (location.isCurrentLocation) {
                Icon(painterResource(ComponentsR.drawable.ic_my_location), null, Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = location.name.substringBefore(","),
                    style = WeatherYouTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (location.isCurrentLocation) {
                        stringResource(R.string.current_location).trim()
                    } else {
                        stringResource(location.currentCondition.getString(location.isDaylight))
                    },
                    style = WeatherYouTheme.typography.bodyMedium,
                    color = if (isSelected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(location.currentWeather.temperatureString(), style = WeatherYouTheme.typography.titleMedium)
            if (isSelected) Icon(Icons.Rounded.Check, null, Modifier.size(24.dp))
        }
    }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(device = Devices.PIXEL_C)
@Composable
private fun CurrentWeatherWidgetConfigurationPreview() {
    WeatherYouTheme {
        CurrentWeatherWidgetConfigurationScreen(
            widgetId = 0,
            uiState = CurrentWeatherWidgetConfigurationUiState(
                locationsList = PreviewWeatherList,
                selectedLocation = PreviewWeatherList.first(),
                shapeStyle = ShapeStyle(WidgetShape.Cookie6),
            ),
            onLocationClicked = { },
            onLookClicked = { },
            onShapeStyleChanged = { },
            onSaveClick = { },
            onCloseClick = { },
        )
    }
}
