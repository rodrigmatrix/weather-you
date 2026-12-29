package com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Masks
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveCloudLayers
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveMoonSphere
import com.rodrigmatrix.weatheryou.components.expressive.displayName
import com.rodrigmatrix.weatheryou.components.expressive.expressivePressWidth
import com.rodrigmatrix.weatheryou.components.expressive.illuminationPercent
import com.rodrigmatrix.weatheryou.components.expressive.rememberExpressivePressGroupState
import com.rodrigmatrix.weatheryou.components.expressive.smoothCurveValueAt
import com.rodrigmatrix.weatheryou.components.extensions.getString
import com.rodrigmatrix.weatheryou.components.focusRing
import com.rodrigmatrix.weatheryou.components.sheetFocus
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ExpressiveConditionPalette
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.expressiveConditionPalette
import com.rodrigmatrix.weatheryou.core.extensions.distanceString
import com.rodrigmatrix.weatheryou.core.extensions.getDayNumberString
import com.rodrigmatrix.weatheryou.core.extensions.getDayString
import com.rodrigmatrix.weatheryou.core.extensions.getFullDate
import com.rodrigmatrix.weatheryou.core.extensions.getHourString
import com.rodrigmatrix.weatheryou.core.extensions.getHourWithMinutesString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.pressureString
import com.rodrigmatrix.weatheryou.core.extensions.pressureUnitString
import com.rodrigmatrix.weatheryou.core.extensions.speedString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.extensions.windDirectionIndicator
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.domain.R as StringR
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private data class ExpressiveSheetPayload(
    val heroValue: String,
    val subtitle: String,
    val chartValues: List<Float>,
    val chartLabels: List<String>,
    val valueFormatter: @Composable (Float) -> String,
    val stat1Label: String,
    val stat1Value: String,
    val stat2Label: String,
    val stat2Value: String,
    val insightTitle: String,
    val insightBody: String,
    /** Fixed ends of the chart. Without them it is stretched between its lowest and highest value. */
    val chartRange: ClosedFloatingPointRange<Float>? = null,
)

/**
 * Fullscreen Blurred Material 3 Expressive Conditions Bottom Sheet (92% height).
 * Matches the approved prototype: unified Condition Switcher + Close top bar,
 * spring-morphing DaysSelector, emphasized Hero Readout, interactive scrubbable
 * Canvas chart with gliding ChartPopupHeader, 2-column quick stats, and Daily Summary.
 */
/**
 * 1:1 In-window synchronized spring-animated fullscreen frosted overlay.
 * Avoids Android ModalBottomSheet separate-window stutter and pairs directly
 * with WeatherDetailsScreen's spring 0.955x scale & deepened backdrop scrim.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveConditionsOverlay(
    viewState: ConditionsViewState,
    progress: Float,
    isOpen: Boolean,
    scrollState: ScrollState,
    onDismissRequest: () -> Unit,
    onTypeChange: (ConditionType) -> Unit,
    onClick: (WeatherDay) -> Unit,
    onTemperatureTypeChange: (TemperatureType) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = isOpen) {
        onDismissRequest()
    }

    val location = viewState.weatherLocation
    val palette = remember(location?.currentCondition, location?.isDaylight) {
        expressiveConditionPalette(
            condition = location?.currentCondition ?: WeatherCondition.Clear,
            isDaylight = location?.isDaylight ?: true,
        )
    }
    val colorScheme = WeatherYouTheme.colorScheme
    val targetSheetGlass = colorScheme.surfaceContainerLow.copy(alpha = 0.76f)
    val targetSheetBorder = colorScheme.outlineVariant.copy(alpha = 0.55f)
    val sheetGlassColor by animateColorAsState(
        targetValue = targetSheetGlass,
        animationSpec = tween(320),
        label = "sheetGlassColor",
    )
    val sheetBorderColor by animateColorAsState(
        targetValue = targetSheetBorder,
        animationSpec = tween(320),
        label = "sheetBorderColor",
    )

    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 90.dp.toPx() }
    // Follows the finger 1:1; a released drag springs back, a dismissed one keeps going from where it is
    val dragScope = rememberCoroutineScope()
    val dragOffsetY = remember { Animatable(0f) }
    val dragReturnSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>()
    LaunchedEffect(isOpen) {
        if (isOpen) dragOffsetY.snapTo(0f)
    }

    val clamped = progress.coerceIn(0f, 1f)
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        val fullHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val dismissInteraction = remember { MutableInteractionSource() }

        // Soft translucent scrim letting the live blurred sky shine through
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF080C16).copy(alpha = 0.34f * clamped))
                .clickable(
                    interactionSource = dismissInteraction,
                    indication = null,
                    enabled = isOpen,
                    onClick = onDismissRequest,
                ),
        )

        // 92% Fullscreen Frosted Sheet sliding smoothly with spatial spring
        Surface(
            shape = WeatherYouExpressiveTokens.SheetTopShape,
            color = sheetGlassColor,
            border = BorderStroke(1.dp, sheetBorderColor),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .sheetFocus(isOpen, scrollState)
                .graphicsLayer {
                    translationY = (1f - progress) * fullHeightPx + dragOffsetY.value.coerceAtLeast(0f)
                },
        ) {
            ExpressiveConditionsSheetContent(
                viewState = viewState,
                scrollState = scrollState,
                onClick = onClick,
                onTypeChange = onTypeChange,
                onTemperatureTypeChange = onTemperatureTypeChange,
                onCloseClicked = onDismissRequest,
                palette = palette,
                onHeaderDragStart = { },
                onHeaderDragDelta = { delta ->
                    dragScope.launch {
                        dragOffsetY.snapTo((dragOffsetY.value + delta).coerceAtLeast(0f))
                    }
                },
                onHeaderDragEnd = {
                    if (dragOffsetY.value > dismissThresholdPx) {
                        onDismissRequest()
                    } else {
                        dragScope.launch { dragOffsetY.animateTo(0f, dragReturnSpec) }
                    }
                },
                onHeaderDragCancel = {
                    dragScope.launch { dragOffsetY.animateTo(0f, dragReturnSpec) }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveConditionsBottomSheet(
    viewState: ConditionsViewState,
    bottomSheetState: SheetState,
    scrollState: ScrollState,
    onDismissRequest: () -> Unit,
    onTypeChange: (ConditionType) -> Unit,
    onClick: (WeatherDay) -> Unit,
    onTemperatureTypeChange: (TemperatureType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = WeatherYouTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        dragHandle = { },
        sheetState = bottomSheetState,
        shape = WeatherYouExpressiveTokens.SheetTopShape,
        tonalElevation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 16.dp else 0.dp,
        containerColor = colorScheme.surfaceContainerLow.copy(alpha = 0.96f),
        scrimColor = Color(0x9E080C16),
    ) {
        ExpressiveConditionsSheetContent(
            viewState = viewState,
            scrollState = scrollState,
            onClick = onClick,
            onTypeChange = onTypeChange,
            onTemperatureTypeChange = onTemperatureTypeChange,
            onCloseClicked = onDismissRequest,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveConditionsSheetContent(
    viewState: ConditionsViewState,
    scrollState: ScrollState,
    onClick: (WeatherDay) -> Unit,
    onTypeChange: (ConditionType) -> Unit,
    onTemperatureTypeChange: (TemperatureType) -> Unit,
    onCloseClicked: () -> Unit,
    modifier: Modifier = Modifier,
    palette: ExpressiveConditionPalette? = null,
    onHeaderDragStart: () -> Unit = {},
    onHeaderDragDelta: (Float) -> Unit = {},
    onHeaderDragEnd: () -> Unit = {},
    onHeaderDragCancel: () -> Unit = {},
) {
    val weatherLocation = viewState.weatherLocation ?: return
    val day = viewState.day ?: return
    val context = LocalContext.current
    val appSettings = LocalWeatherYouAppSettings.current
    val temperaturePreference = appSettings.temperaturePreference
    val colorScheme = WeatherYouTheme.colorScheme
    val basePalette = palette ?: remember(weatherLocation.currentCondition, weatherLocation.isDaylight) {
        expressiveConditionPalette(weatherLocation.currentCondition, weatherLocation.isDaylight)
    }
    // Sheet chrome (surfaces, borders, chips, controls, text) follows the app's Material 3 theme,
    // while semantic chart colors (thermal gradient, UV spectrum, solar arc, etc.) stay intact.
    val resolvedPalette = basePalette.copy(
        sheetGlass = colorScheme.surfaceContainerLow.copy(alpha = 0.76f),
        tileGlass = colorScheme.surfaceContainerHigh.copy(alpha = 0.68f),
        sheetBorder = colorScheme.outlineVariant.copy(alpha = 0.55f),
        accent = colorScheme.primary,
        onAccent = colorScheme.onPrimary,
    )
    val accentColor by animateColorAsState(
        targetValue = resolvedPalette.accent,
        animationSpec = tween(380),
        label = "sheetAccent",
    )
    val onAccentColor by animateColorAsState(
        targetValue = resolvedPalette.onAccent,
        animationSpec = tween(380),
        label = "sheetOnAccent",
    )
    val chartLineColor by animateColorAsState(
        targetValue = resolvedPalette.chartLine,
        animationSpec = tween(380),
        label = "sheetChartLine",
    )

    val primaryTextColor = colorScheme.onSurface
    val secondaryTextColor = colorScheme.onSurfaceVariant
    val mutedTextColor = colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
    val axisTextColor = colorScheme.onSurfaceVariant.copy(alpha = 0.80f)
    val dividerColor = colorScheme.outlineVariant.copy(alpha = 0.55f)
    val dropdownContainerColor = colorScheme.surfaceContainerHighest
    val chipUnselectedBg = colorScheme.surfaceContainerHigh
    val dragHandleColor = colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
    val chartGuideColor = colorScheme.onSurface.copy(alpha = 0.28f)

    var expandedMenu by remember { mutableStateOf(false) }
    val menuIconRotation by animateFloatAsState(
        targetValue = if (expandedMenu) 180f else 0f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "conditionMenuChevron",
    )

    val glassTileColor = resolvedPalette.tileGlass
    val glassBorder = BorderStroke(1.dp, resolvedPalette.sheetBorder)
    val payload = buildExpressiveSheetPayload(
        type = viewState.type,
        temperatureType = viewState.temperatureType,
        temperaturePreference = temperaturePreference,
        location = weatherLocation,
        day = day,
        context = context,
    )

    var activePointIndex by remember(viewState.type, viewState.temperatureType, day.dateTime) {
        mutableIntStateOf((payload.chartValues.size / 2).coerceAtLeast(0))
    }

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        // Pinned Drag Handle + Unified M3E Top Bar (supports vertical swipe-down-to-dismiss)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { onHeaderDragStart() },
                        onVerticalDrag = { _, dragAmount -> onHeaderDragDelta(dragAmount) },
                        onDragEnd = { onHeaderDragEnd() },
                        onDragCancel = { onHeaderDragCancel() },
                    )
                },
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 2.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(dragHandleColor),
            )

            // 1. Unified M3E Top Bar: Condition Switcher Pill (left) + 48dp Circular Close (right)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Box {
                    Surface(
                        onClick = { expandedMenu = !expandedMenu },
                        shape = CircleShape,
                        color = glassTileColor,
                        border = glassBorder,
                        modifier = Modifier.focusRing(CircleShape),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        ) {
                            Icon(
                                imageVector = viewState.type.toMaterialIcon(),
                                contentDescription = viewState.type.getTitle(),
                                tint = primaryTextColor,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = viewState.type.getTitle(),
                                color = primaryTextColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = primaryTextColor,
                                modifier = Modifier
                                    .size(18.dp)
                                    .rotate(menuIconRotation),
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expandedMenu,
                        shape = RoundedCornerShape(22.dp),
                        containerColor = dropdownContainerColor,
                        onDismissRequest = { expandedMenu = false },
                    ) {
                        ConditionType.entries.filter { type ->
                            type != ConditionType.AirQuality || weatherLocation.airQuality != null
                        }.forEach { condition ->
                            val selected = condition == viewState.type
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = condition.getTitle(),
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) accentColor else primaryTextColor,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = condition.toMaterialIcon(),
                                        contentDescription = condition.getTitle(),
                                        tint = if (selected) accentColor else primaryTextColor.copy(alpha = 0.8f),
                                        modifier = Modifier.size(19.dp),
                                    )
                                },
                                onClick = {
                                    onTypeChange(condition)
                                    expandedMenu = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                            )
                        }
                    }
                }

                Surface(
                    onClick = onCloseClicked,
                    shape = CircleShape,
                    color = glassTileColor,
                    border = glassBorder,
                    modifier = Modifier.focusRing(CircleShape).size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            tint = primaryTextColor,
                            contentDescription = stringResource(StringR.string.nav_close),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
        ) {
        // 2. Specialized Pages: Moon (Apple Weather style) & Sunrise/Sunset (Solar Horizon Arc)
        if (viewState.type == ConditionType.Moon) {
            ExpressiveMoonFullscreenContent(
                day = day,
                days = weatherLocation.days,
                onSelectDay = onClick,
                context = context,
                primaryTextColor = primaryTextColor,
                secondaryTextColor = secondaryTextColor,
                mutedTextColor = mutedTextColor,
                dividerColor = dividerColor,
            )
            return@Column
        }

        if (viewState.type == ConditionType.AirQuality) {
            ExpressiveAirQualityContent(
                airQuality = weatherLocation.airQuality,
                tileColor = glassTileColor,
                tileBorder = glassBorder,
            )
            return@Column
        }

        // Standard Condition & Sunrise/Sunset: Spring-Morphing DaysSelector Pill Strip
        ExpressiveDaysSelector(
            selectedDay = day,
            days = weatherLocation.days,
            accentColor = accentColor,
            onAccentColor = onAccentColor,
            unselectedBgColor = chipUnselectedBg,
            unselectedFgColor = primaryTextColor,
            onClick = onClick,
        )

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(
            color = dividerColor,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(14.dp))

        if (viewState.type == ConditionType.SunriseSunset) {
            ExpressiveSunriseSunsetContent(
                day = day,
                currentTime = weatherLocation.currentTime,
                palette = resolvedPalette,
                modifier = Modifier.fillMaxWidth(),
            )
            return@Column
        }

        // 3. Emphasized Hero Readout
        Column(modifier = Modifier.padding(horizontal = 18.dp)) {
            Crossfade(targetState = day.dateTime.getFullDate(), label = "sheetDate") { dateText ->
                Text(
                    text = dateText,
                    color = mutedTextColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(4.dp))
            Crossfade(targetState = payload.heroValue, label = "sheetHeroVal") { valText ->
                Text(
                    text = valText,
                    color = primaryTextColor,
                    style = WeatherYouExpressiveTokens.MetricValueStyle.copy(
                        fontSize = 44.sp,
                        lineHeight = 46.sp,
                        letterSpacing = (-1.5).sp,
                    ),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = payload.subtitle,
                color = secondaryTextColor,
                fontSize = 13.sp,
            )

            // Actual / Feels Like M3E Segmented Toggle Pill (Conditions only)
            if (viewState.type == ConditionType.Conditions) {
                Spacer(Modifier.height(14.dp))
                ExpressiveTemperatureTypeSelector(
                    selected = viewState.temperatureType,
                    accentColor = accentColor,
                    onAccentColor = onAccentColor,
                    unselectedBgColor = chipUnselectedBg,
                    unselectedFgColor = primaryTextColor,
                    borderColor = resolvedPalette.sheetBorder,
                    onSelect = onTemperatureTypeChange,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // 4. Interactive Scrubbable Chart Card with Gliding ChartPopupHeader
        if (payload.chartValues.size >= 2) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = glassTileColor,
                border = glassBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val safeIdx = activePointIndex.coerceIn(0, payload.chartValues.lastIndex)
                    val targetFraction = safeIdx.toFloat() / (payload.chartValues.lastIndex.coerceAtLeast(1))
                    val animatedFraction by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
                        label = "chartPopupGlide",
                    )
                    val activeValue = payload.chartValues[safeIdx]
                    val activePointAccent by animateColorAsState(
                        targetValue = semanticValueColor(
                            type = viewState.type,
                            value = activeValue,
                            temperaturePreference = temperaturePreference,
                            fallback = accentColor,
                        ),
                        animationSpec = tween(220),
                        label = "chartActivePillColor",
                    )
                    val activePointOnAccent = remember(activePointAccent, onAccentColor) {
                        val lum = (0.299f * activePointAccent.red +
                            0.587f * activePointAccent.green +
                            0.114f * activePointAccent.blue)
                        if (lum > 0.52f) Color(0xFF141821) else Color.White
                    }

                    // Gliding Semantic-Colored ChartPopupHeader Pill (exact measured width)
                    var pillWidthPx by remember { mutableIntStateOf(0) }
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp),
                    ) {
                        val xPx = ((constraints.maxWidth * animatedFraction) - (pillWidthPx / 2f))
                            .roundToInt()
                            .coerceIn(0, (constraints.maxWidth - pillWidthPx).coerceAtLeast(0))
                        Surface(
                            shape = CircleShape,
                            color = activePointAccent,
                            modifier = Modifier
                                .onSizeChanged { pillWidthPx = it.width }
                                .offset { IntOffset(xPx, 0) },
                        ) {
                            Text(
                                text = "${payload.chartLabels[safeIdx]}\u2003${payload.valueFormatter(activeValue)}",
                                color = activePointOnAccent,
                                style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Animated Draw Progress
                    val minV = payload.chartRange?.start ?: payload.chartValues.minOrNull() ?: 0f
                    val maxV = payload.chartRange?.endInclusive ?: payload.chartValues.maxOrNull() ?: 1f
                    val span = (maxV - minV).takeIf { it > 0.01f } ?: 1f

                    // First open draws the line in; later day/metric changes morph the current curve
                    val targetCurve = remember(payload.chartValues) {
                        payload.chartValues.map { (it - minV) / span }
                    }
                    val chartMorph = remember { ChartMorphState(targetCurve) }
                    val drawProgress = remember { Animatable(0f) }
                    LaunchedEffect(Unit) {
                        drawProgress.animateTo(1f, tween(durationMillis = 760, delayMillis = 140, easing = FastOutSlowInEasing))
                    }
                    LaunchedEffect(targetCurve) { chartMorph.morphTo(targetCurve) }

                    val haptic = LocalHapticFeedback.current
                    val scrubTo: (Int) -> Unit = { idx ->
                        if (idx != activePointIndex) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activePointIndex = idx
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .focusRing(RoundedCornerShape(16.dp))
                            .onKeyEvent {
                                val step = when (it.key) {
                                    Key.DirectionLeft -> -1
                                    Key.DirectionRight -> 1
                                    else -> return@onKeyEvent false
                                }
                                if (it.type == KeyEventType.KeyDown) {
                                    scrubTo((safeIdx + step).coerceIn(0, payload.chartValues.lastIndex))
                                }
                                true
                            }
                            .focusable()
                            .pointerInput(payload.chartValues) {
                                detectTapGestures { offset ->
                                    val idx = ((offset.x / size.width) * payload.chartValues.lastIndex)
                                        .roundToInt()
                                        .coerceIn(0, payload.chartValues.lastIndex)
                                    scrubTo(idx)
                                }
                            }
                            .pointerInput(payload.chartValues) {
                                detectHorizontalDragGestures { change, _ ->
                                    val idx = ((change.position.x / size.width) * payload.chartValues.lastIndex)
                                        .roundToInt()
                                        .coerceIn(0, payload.chartValues.lastIndex)
                                    scrubTo(idx)
                                }
                            },
                    ) {
                        val padX = 12.dp.toPx()
                        val padTop = 12.dp.toPx()
                        val padBot = 10.dp.toPx()
                        val usableW = size.width - padX * 2f
                        val usableH = size.height - padTop - padBot
                        val count = payload.chartValues.size

                        val curve = chartMorph.curve(targetCurve)
                        val points = curve.mapIndexed { i, norm ->
                            val x = padX + (i.toFloat() / (count - 1).coerceAtLeast(1)) * usableW
                            val y = padTop + (1f - norm) * usableH
                            Offset(x, y)
                        }

                        // Vertical dashed hairline at active scrubbed point
                        val guideX = padX + animatedFraction * usableW
                        drawLine(
                            color = chartGuideColor,
                            start = Offset(guideX, 4.dp.toPx()),
                            end = Offset(guideX, size.height - padBot),
                            strokeWidth = 1.2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                        )

                        // Smooth curve + area fill
                        val linePath = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                val prev = points[i - 1]
                                val curr = points[i]
                                val midX = (prev.x + curr.x) / 2f
                                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                            }
                        }
                        val areaPath = Path().apply {
                            addPath(linePath)
                            lineTo(points.last().x, size.height - padBot)
                            lineTo(points.first().x, size.height - padBot)
                            close()
                        }
                        val semanticGradientColors = semanticVerticalGradient(
                            type = viewState.type,
                            minVal = minV,
                            maxVal = maxV,
                            temperaturePreference = temperaturePreference,
                            fallbackLine = chartLineColor,
                        )
                        val fillProgress = drawProgress.value.coerceIn(0f, 1f)
                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                colors = semanticGradientColors.mapIndexed { i, c ->
                                    val fade = 1f - (i.toFloat() / semanticGradientColors.size.coerceAtLeast(1)) * 0.72f
                                    c.copy(alpha = 0.42f * fade * fillProgress)
                                } + Color.Transparent,
                                startY = padTop,
                                endY = size.height - padBot,
                            ),
                        )
                        val revealX = padX + usableW * fillProgress + 4.dp.toPx()
                        clipRect(right = revealX) {
                            drawPath(
                                path = linePath,
                                brush = Brush.verticalGradient(
                                    colors = semanticGradientColors,
                                    startY = padTop,
                                    endY = size.height - padBot,
                                ),
                                style = Stroke(
                                    width = 3.2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )
                        }

                        // Data points (only draw active ring + subtle markers so 24h curve stays clean)
                        points.forEachIndexed { idx, pt ->
                            val ptColor = semanticValueColor(
                                type = viewState.type,
                                value = payload.chartValues[idx],
                                temperaturePreference = temperaturePreference,
                                fallback = chartLineColor,
                            )
                            if (idx != safeIdx && pt.x <= revealX && (count <= 14 || idx % 2 == 0)) {
                                drawCircle(
                                    color = ptColor,
                                    radius = 2.6.dp.toPx(),
                                    center = pt,
                                )
                            }
                        }

                        // Active marker glides along the curve together with the popup pill
                        val markerScale = ((fillProgress - 0.6f) / 0.4f).coerceIn(0f, 1f)
                        val marker = Offset(
                            x = guideX,
                            y = padTop + (1f - smoothCurveValueAt(curve, animatedFraction)) * usableH,
                        )
                        drawCircle(activePointAccent.copy(alpha = 0.32f), 10.dp.toPx() * markerScale, marker)
                        drawCircle(Color.White, 5.5.dp.toPx() * markerScale, marker)
                        drawCircle(activePointAccent, 3.dp.toPx() * markerScale, marker)
                    }

                    Spacer(Modifier.height(6.dp))

                    // Time Axis
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val step = (payload.chartLabels.size / 4).coerceAtLeast(1)
                        val axisLabels = listOfNotNull(
                            payload.chartLabels.firstOrNull(),
                            payload.chartLabels.getOrNull(step),
                            payload.chartLabels.getOrNull(step * 2),
                            payload.chartLabels.getOrNull(step * 3),
                            payload.chartLabels.lastOrNull(),
                        ).distinct()
                        axisLabels.forEach { lbl ->
                            Text(
                                text = lbl,
                                color = axisTextColor,
                                style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 10.sp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 5. 2-Column Quick Stats Tiles
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = glassTileColor,
                border = glassBorder,
                modifier = Modifier.weight(1f),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = payload.stat1Label,
                        color = mutedTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = payload.stat1Value,
                        color = primaryTextColor,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = glassTileColor,
                border = glassBorder,
                modifier = Modifier.weight(1f),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = payload.stat2Label,
                        color = mutedTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = payload.stat2Value,
                        color = primaryTextColor,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Cloud heights are only measured for the current moment
        val hasCloudLayers = with(weatherLocation) { cloudCoverLow > 0.0 || cloudCoverMid > 0.0 || cloudCoverHigh > 0.0 }
        if (viewState.type == ConditionType.CloudCover && viewState.isCurrentDay && hasCloudLayers) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = glassTileColor,
                border = glassBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(15.dp)) {
                    Text(
                        text = stringResource(StringR.string.cloud_layers),
                        color = primaryTextColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(10.dp))
                    ExpressiveCloudLayers(
                        low = weatherLocation.cloudCoverLow,
                        mid = weatherLocation.cloudCoverMid,
                        high = weatherLocation.cloudCoverHigh,
                        primaryColor = primaryTextColor,
                        mutedColor = secondaryTextColor,
                        trackColor = colorScheme.onSurface.copy(alpha = 0.12f),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // 6. Daily Summary Insight Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = glassTileColor,
            border = glassBorder,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column(modifier = Modifier.padding(15.dp)) {
                Text(
                    text = payload.insightTitle,
                    color = primaryTextColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = payload.insightBody,
                    color = secondaryTextColor,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }
        }
    }
}

@Composable
private fun buildExpressiveSheetPayload(
    type: ConditionType,
    temperatureType: TemperatureType,
    temperaturePreference: TemperaturePreference,
    location: WeatherLocation,
    day: WeatherDay,
    context: android.content.Context,
): ExpressiveSheetPayload {
    val hours = day.hours.ifEmpty { location.hours }.take(24)
    val labels = if (hours.isNotEmpty()) {
        hours.map { it.dateTime.getHourString(context) }
    } else {
        listOf(day.dateTime.getHourString(context))
    }

    return when (type) {
        ConditionType.UvIndex -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.uvIndex.toFloat() }
            else listOf(location.uvIndex.toFloat())
            val peak = (vals.maxOrNull() ?: location.uvIndex.toFloat()).roundToInt()
            ExpressiveSheetPayload(
                heroValue = "$peak",
                subtitle = when {
                    peak >= 6 -> stringResource(StringR.string.uv_protection)
                    peak >= 3 -> stringResource(StringR.string.moderate)
                    else -> stringResource(StringR.string.low)
                },
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { "${it.roundToInt()}" },
                stat1Label = stringResource(StringR.string.peak),
                stat1Value = "$peak",
                stat2Label = stringResource(StringR.string.now),
                stat2Value = "${location.uvIndex.roundToInt()}",
                insightTitle = stringResource(StringR.string.uv_index),
                insightBody = stringResource(StringR.string.uv_summary, labels[vals.indexOfMax()], "$peak"),
            )
        }
        ConditionType.Wind -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.windSpeed.toFloat() }
            else listOf(location.windSpeed.toFloat())
            ExpressiveSheetPayload(
                heroValue = location.windSpeed.speedString(),
                subtitle = stringResource(StringR.string.wind_gusts_up_to, location.windDirection.windDirectionIndicator(), location.windGust.speedString()),
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { it.toDouble().speedString() },
                stat1Label = stringResource(StringR.string.wind_direction),
                stat1Value = location.windDirection.windDirectionIndicator(),
                stat2Label = stringResource(StringR.string.gusts),
                stat2Value = location.windGust.speedString(),
                insightTitle = stringResource(StringR.string.wind),
                insightBody = stringResource(
                    StringR.string.wind_summary,
                    labels[vals.indexOfMax()],
                    vals.max().toDouble().speedString(),
                    labels[vals.indexOfMin()],
                    vals.min().toDouble().speedString(),
                ),
            )
        }
        ConditionType.Precipitation -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.precipitationProbability.toFloat() }
            else listOf(day.precipitationProbability.toFloat())
            ExpressiveSheetPayload(
                heroValue = day.precipitationProbability.percentageString(),
                subtitle = stringResource(StringR.string.chance_of_precipitation_title),
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { "${it.roundToInt()}%" },
                stat1Label = stringResource(StringR.string.peak),
                stat1Value = vals.max().toDouble().percentageString(),
                stat2Label = stringResource(StringR.string.humidity),
                stat2Value = location.humidity.percentageString(),
                insightTitle = stringResource(StringR.string.precipitation),
                insightBody = if (vals.max() < 10f) {
                    stringResource(StringR.string.precipitation_summary_dry)
                } else {
                    stringResource(
                        StringR.string.precipitation_summary,
                        labels[vals.indexOfMax()],
                        vals.max().toDouble().percentageString(),
                    )
                },
            )
        }
        ConditionType.Humidity -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.humidity.toFloat() }
            else listOf(location.humidity.toFloat())
            ExpressiveSheetPayload(
                heroValue = location.humidity.percentageString(),
                subtitle = "${stringResource(StringR.string.dew_point)} ${location.dewPoint.temperatureString()}",
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { "${it.roundToInt()}%" },
                stat1Label = stringResource(StringR.string.dew_point),
                stat1Value = location.dewPoint.temperatureString(),
                stat2Label = stringResource(StringR.string.average),
                stat2Value = "${vals.average().roundToInt()}%",
                insightTitle = stringResource(StringR.string.humidity),
                insightBody = stringResource(
                    StringR.string.humidity_summary,
                    labels[vals.indexOfMax()],
                    vals.max().toDouble().percentageString(),
                    labels[vals.indexOfMin()],
                    vals.min().toDouble().percentageString(),
                ),
            )
        }
        ConditionType.Pressure -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.pressure.toFloat() }
            else listOf(location.pressure.toFloat())
            ExpressiveSheetPayload(
                heroValue = "${location.pressure.pressureString()} ${location.pressure.pressureUnitString()}",
                subtitle = location.pressureTrend.label(),
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { it.toDouble().pressureString() },
                stat1Label = stringResource(StringR.string.trend),
                stat1Value = location.pressureTrend.label(),
                stat2Label = stringResource(StringR.string.now),
                stat2Value = location.pressure.pressureString(),
                insightTitle = stringResource(StringR.string.pressure),
                insightBody = stringResource(
                    StringR.string.day_range_summary,
                    "${vals.min().toDouble().pressureString()} ${location.pressure.pressureUnitString()}",
                    "${vals.max().toDouble().pressureString()} ${location.pressure.pressureUnitString()}",
                ),
            )
        }
        ConditionType.Visibility -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.visibility.toFloat() }
            else listOf(location.visibility.toFloat())
            ExpressiveSheetPayload(
                heroValue = location.visibility.distanceString(),
                subtitle = "${stringResource(StringR.string.cloud_cover)} ${location.cloudCover.percentageString()}",
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { it.toDouble().distanceString() },
                stat1Label = stringResource(StringR.string.cloud_cover),
                stat1Value = location.cloudCover.percentageString(),
                stat2Label = stringResource(StringR.string.lowest),
                stat2Value = vals.min().toDouble().distanceString(),
                insightTitle = stringResource(StringR.string.visibility),
                insightBody = stringResource(
                    StringR.string.day_range_summary,
                    vals.min().toDouble().distanceString(),
                    vals.max().toDouble().distanceString(),
                ),
            )
        }
        ConditionType.CloudCover -> {
            val isToday = location.days.firstOrNull() == day
            val vals = if (hours.isNotEmpty()) hours.map { it.cloudCover.toFloat() } else listOf(location.cloudCover.toFloat())
            val clearest = vals.indices.minBy { vals[it] }
            val cloudiest = vals.indices.maxBy { vals[it] }
            val average = vals.average().percentageString()
            ExpressiveSheetPayload(
                heroValue = if (isToday) location.cloudCover.percentageString() else average,
                subtitle = if (isToday) {
                    stringResource(location.currentCondition.getString(location.isDaylight))
                } else {
                    stringResource(StringR.string.cloud_day_average)
                },
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { it.toDouble().percentageString() },
                stat1Label = stringResource(StringR.string.cloud_clearest),
                stat1Value = labels[clearest],
                stat2Label = stringResource(StringR.string.cloud_cloudiest),
                stat2Value = labels[cloudiest],
                insightTitle = stringResource(StringR.string.cloud_cover),
                insightBody = if (vals[cloudiest] - vals[clearest] < 10f) {
                    stringResource(StringR.string.cloud_summary_steady, average)
                } else {
                    stringResource(
                        StringR.string.cloud_summary,
                        labels[clearest],
                        vals[clearest].toDouble().percentageString(),
                        labels[cloudiest],
                        vals[cloudiest].toDouble().percentageString(),
                    )
                },
                chartRange = 0f..100f,
            )
        }
        // These have their own pages
        ConditionType.AirQuality, ConditionType.SunriseSunset, ConditionType.Moon -> ExpressiveSheetPayload(
            heroValue = "",
            subtitle = "",
            chartValues = emptyList(),
            chartLabels = emptyList(),
            valueFormatter = { "" },
            stat1Label = "",
            stat1Value = "",
            stat2Label = "",
            stat2Value = "",
            insightTitle = "",
            insightBody = "",
        )
        ConditionType.Conditions -> {
            val isFeelsLike = temperatureType == TemperatureType.FeelsLike
            val rawCelsiusVals = if (hours.isNotEmpty()) {
                hours.map { if (isFeelsLike) it.feelsLike.toFloat() else it.temperature.toFloat() }
            } else {
                listOf(
                    day.minTemperature.toFloat(),
                    ((day.minTemperature + day.maxTemperature) / 2.0).toFloat(),
                    day.maxTemperature.toFloat(),
                    ((day.minTemperature + day.maxTemperature) / 2.0).toFloat(),
                    day.minTemperature.toFloat(),
                )
            }
            val displayVals = rawCelsiusVals.map { c ->
                when (temperaturePreference) {
                    TemperaturePreference.METRIC -> c
                    TemperaturePreference.IMPERIAL -> (c * 1.8f) + 32f
                    TemperaturePreference.KELVIN -> c + 273.15f
                }
            }
            val heroText = if (isFeelsLike) {
                val maxFl = (rawCelsiusVals.maxOrNull() ?: location.feelsLike.toFloat()).toDouble()
                val minFl = (rawCelsiusVals.minOrNull() ?: location.feelsLike.toFloat()).toDouble()
                "${maxFl.temperatureString()} / ${minFl.temperatureString()}"
            } else {
                "${day.maxTemperature.temperatureString()} / ${day.minTemperature.temperatureString()}"
            }
            ExpressiveSheetPayload(
                heroValue = heroText,
                subtitle = if (isFeelsLike) {
                    stringResource(StringR.string.actual_temperature, location.currentWeather.temperatureString())
                } else {
                    "${stringResource(StringR.string.rain_chance)} ${day.precipitationProbability.percentageString()}, " +
                        "${stringResource(StringR.string.wind)} ${day.windSpeed.speedString()}"
                },
                chartValues = displayVals,
                chartLabels = labels,
                valueFormatter = { "${it.roundToInt()}°" },
                stat1Label = stringResource(if (isFeelsLike) StringR.string.actual else StringR.string.feels_like),
                stat1Value = if (isFeelsLike) location.currentWeather.temperatureString() else location.feelsLike.temperatureString(),
                stat2Label = stringResource(StringR.string.rain_chance),
                stat2Value = day.precipitationProbability.percentageString(),
                insightTitle = stringResource(if (isFeelsLike) StringR.string.feels_like else StringR.string.daily_forecast),
                insightBody = if (isFeelsLike) {
                    stringResource(StringR.string.feels_like_summary, location.humidity.percentageString(), day.windSpeed.speedString())
                } else {
                    stringResource(
                        StringR.string.day_summary,
                        day.maxTemperature.temperatureString(),
                        day.minTemperature.temperatureString(),
                        day.windSpeed.speedString(),
                    )
                },
            )
        }
    }
}

private fun List<Float>.indexOfMax(): Int = indices.maxBy { this[it] }

private fun List<Float>.indexOfMin(): Int = indices.minBy { this[it] }

@Composable
private fun PressureTrend.label(): String = stringResource(
    when (this) {
        PressureTrend.Rising -> StringR.string.pressure_rising
        PressureTrend.Falling -> StringR.string.pressure_falling
        PressureTrend.Steady -> StringR.string.pressure_steady
    },
)

private fun ConditionType.toMaterialIcon(): ImageVector = when (this) {
    ConditionType.Conditions -> Icons.Rounded.Thermostat
    ConditionType.UvIndex -> Icons.Rounded.WbSunny
    ConditionType.Wind -> Icons.Rounded.Air
    ConditionType.Precipitation -> Icons.Rounded.WaterDrop
    ConditionType.Humidity -> Icons.Rounded.WaterDrop
    ConditionType.Visibility -> Icons.Rounded.Visibility
    ConditionType.Pressure -> Icons.Rounded.Speed
    ConditionType.SunriseSunset -> Icons.Rounded.WbTwilight
    ConditionType.Moon -> Icons.Rounded.NightsStay
    ConditionType.CloudCover -> Icons.Rounded.Cloud
    ConditionType.AirQuality -> Icons.Rounded.Masks
}

/**
 * Apple-Weather-inspired Fullscreen Moon Page inside the blurred Expressive overlay:
 * Sculpted Moon sphere, phase title + date, interactive scrubbable timeline ruler,
 * and hairline-divided illumination / moonset / moonrise / next full moon / distance rows.
 */
@Composable
private fun ExpressiveMoonFullscreenContent(
    day: WeatherDay,
    days: List<WeatherDay>,
    onSelectDay: (WeatherDay) -> Unit,
    context: android.content.Context,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    mutedTextColor: Color,
    dividerColor: Color,
) {
    val selectedIdx = days.indexOf(day).coerceAtLeast(0)
    val daysToFull = remember(day.moonPhase) {
        when (day.moonPhase) {
            MoonPhase.Full -> 29
            MoonPhase.WaningGibbous -> 25
            MoonPhase.ThirdQuarter -> 22
            MoonPhase.WaningCrescent -> 18
            MoonPhase.New -> 15
            MoonPhase.WaxingCrescent -> 11
            MoonPhase.FirstQuarter -> 7
            MoonPhase.WaxingGibbous -> 3
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(8.dp))

        // Large Sculpted Moon Sphere
        ExpressiveMoonSphere(
            moonPhase = day.moonPhase,
            modifier = Modifier.size(168.dp),
        )

        Spacer(Modifier.height(18.dp))

        Crossfade(targetState = day.moonPhase.displayName(), label = "moonPhaseName") { phaseTitle ->
            Text(
                text = phaseTitle,
                color = primaryTextColor,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
            )
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = day.dateTime.getFullDate(),
            color = secondaryTextColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )

        Spacer(Modifier.height(20.dp))

        // Interactive Scrubbable Day Timeline Ruler
        if (days.isNotEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(days) {
                        detectTapGestures { offset ->
                            val idx = ((offset.x / size.width) * days.lastIndex)
                                .roundToInt()
                                .coerceIn(0, days.lastIndex)
                            onSelectDay(days[idx])
                        }
                    }
                    .pointerInput(days) {
                        detectHorizontalDragGestures { change, _ ->
                            val idx = ((change.position.x / size.width) * days.lastIndex)
                                .roundToInt()
                                .coerceIn(0, days.lastIndex)
                            onSelectDay(days[idx])
                        }
                    },
            ) {
                // Ruler ticks + pointer triangle
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                ) {
                    val tickCount = 41
                    val stepX = size.width / (tickCount - 1)
                    for (i in 0 until tickCount) {
                        val isMajor = i % 8 == 0
                        val x = i * stepX
                        drawLine(
                            color = primaryTextColor.copy(alpha = if (isMajor) 0.85f else 0.28f),
                            start = Offset(x, if (isMajor) 4.dp.toPx() else 9.dp.toPx()),
                            end = Offset(x, size.height - 2.dp.toPx()),
                            strokeWidth = if (isMajor) 2.dp.toPx() else 1.2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                    val selFrac = selectedIdx.toFloat() / days.lastIndex.coerceAtLeast(1)
                    val ptrX = selFrac * size.width
                    val tri = Path().apply {
                        moveTo(ptrX, 14.dp.toPx())
                        lineTo(ptrX - 6.dp.toPx(), 2.dp.toPx())
                        lineTo(ptrX + 6.dp.toPx(), 2.dp.toPx())
                        close()
                    }
                    drawPath(path = tri, color = primaryTextColor)
                }

                Spacer(Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    days.take(5).forEachIndexed { idx, d ->
                        val active = idx == selectedIdx
                        Text(
                            text = (if (idx == 0) stringResource(StringR.string.today) else d.dateTime.getDayString()).uppercase(),
                            color = if (active) primaryTextColor else mutedTextColor,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier
                                .focusRing(CircleShape)
                                .clip(CircleShape)
                                .clickable { onSelectDay(d) }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // Hairline-Divided Lunar Metric Rows
        MoonDetailRow(
            label = stringResource(StringR.string.illumination),
            value = "${day.moonPhase.illuminationPercent()}%",
            primaryTextColor = primaryTextColor,
            dividerColor = dividerColor,
        )
        MoonDetailRow(
            label = stringResource(StringR.string.moonset),
            value = day.moonset?.getHourWithMinutesString(context) ?: "—",
            primaryTextColor = primaryTextColor,
            dividerColor = dividerColor,
        )
        MoonDetailRow(
            label = stringResource(StringR.string.moonrise),
            value = day.moonrise?.getHourWithMinutesString(context) ?: "—",
            primaryTextColor = primaryTextColor,
            dividerColor = dividerColor,
        )
        MoonDetailRow(
            label = stringResource(StringR.string.next_full_moon),
            value = if (daysToFull == 0) stringResource(StringR.string.today) else pluralStringResource(StringR.plurals.days_count, daysToFull, daysToFull),
            primaryTextColor = primaryTextColor,
            dividerColor = dividerColor,
            showDivider = false,
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MoonDetailRow(
    label: String,
    value: String,
    primaryTextColor: Color,
    dividerColor: Color,
    showDivider: Boolean = true,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 13.dp),
        ) {
            Text(
                text = label,
                color = primaryTextColor.copy(alpha = 0.88f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = value,
                color = primaryTextColor,
                style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
        if (showDivider) {
            HorizontalDivider(color = dividerColor)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveDaysSelector(
    selectedDay: WeatherDay,
    days: List<WeatherDay>,
    accentColor: Color,
    onAccentColor: Color,
    unselectedBgColor: Color,
    unselectedFgColor: Color,
    onClick: (WeatherDay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pressGroup = rememberExpressivePressGroupState()
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
    ) {
        itemsIndexed(days) { index, item ->
            val interactionSource = remember { MutableInteractionSource() }
            pressGroup.TrackPress(index, interactionSource)
            val isSelected = item == selectedDay
            val cornerRadius by animateDpAsState(
                targetValue = if (isSelected) 24.dp else 14.dp,
                animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
                label = "dayChipRadius",
            )
            val chipScale by animateFloatAsState(
                targetValue = if (isSelected) 1f else 0.94f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
                label = "dayChipScale",
            )
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) accentColor else unselectedBgColor,
                animationSpec = tween(220),
                label = "dayChipBg",
            )
            val fgColor by animateColorAsState(
                targetValue = if (isSelected) onAccentColor else unselectedFgColor,
                animationSpec = tween(220),
                label = "dayChipFg",
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .expressivePressWidth(
                        state = pressGroup,
                        index = index,
                        count = days.size,
                        expand = 14.dp,
                        baseWidth = 54.dp,
                    )
                    .graphicsLayer {
                        scaleX = chipScale
                        scaleY = chipScale
                    }
                    .focusRing(RoundedCornerShape(cornerRadius))
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(bgColor)
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        onClick = { onClick(item) },
                    )
                    .padding(vertical = 9.dp, horizontal = 4.dp),
            ) {
                Text(
                    text = item.dateTime.getDayString(),
                    color = fgColor.copy(alpha = if (isSelected) 0.9f else 0.72f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    text = item.dateTime.getDayNumberString(),
                    color = fgColor,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                )
            }
        }
    }
}

/**
 * Maps a chart data value to its meteorological semantic color:
 * - UV Index: 0–2 Green, 3–5 Yellow, 6–7 Orange, 8–10 Red, 11+ Violet
 * - Conditions (Temperature): Freezing cyan -> Cool blue -> Mild green -> Warm amber -> Hot coral/red
 * - Precipitation / Humidity / Wind: Condition-appropriate atmospheric accents
 */
private fun semanticValueColor(
    type: ConditionType,
    value: Float,
    temperaturePreference: TemperaturePreference,
    fallback: Color,
): Color = when (type) {
    ConditionType.UvIndex -> uvIndexColor(value)
    ConditionType.Conditions -> temperatureThermalColor(value, temperaturePreference)
    ConditionType.Precipitation -> when {
        value >= 70f -> Color(0xFF38BDF8)
        value >= 35f -> Color(0xFF60A5FA)
        else -> Color(0xFF93C5FD)
    }
    ConditionType.Humidity -> when {
        value >= 80f -> Color(0xFF22D3EE)
        value >= 50f -> Color(0xFF38BDF8)
        else -> Color(0xFF7DD3FC)
    }
    ConditionType.Wind -> when {
        value >= 40f -> Color(0xFFF97316)
        value >= 20f -> Color(0xFFFACC15)
        else -> Color(0xFF4ADE80)
    }
    else -> fallback
}

/**
 * Builds a top-to-bottom vertical gradient matching the exact Y-value range [maxVal..minVal]
 * on the chart so the curve & area fill shift color accurately with height.
 */
private fun semanticVerticalGradient(
    type: ConditionType,
    minVal: Float,
    maxVal: Float,
    temperaturePreference: TemperaturePreference,
    fallbackLine: Color,
): List<Color> = when (type) {
    ConditionType.UvIndex,
    ConditionType.Conditions,
    ConditionType.Precipitation,
    ConditionType.Humidity,
    ConditionType.Wind -> {
        val steps = 6
        val span = (maxVal - minVal).takeIf { it > 0.01f } ?: 1f
        List(steps) { i ->
            val fracFromTop = i.toFloat() / (steps - 1)
            val v = maxVal - fracFromTop * span
            semanticValueColor(type, v, temperaturePreference, fallbackLine)
        }
    }
    else -> listOf(fallbackLine, fallbackLine.copy(alpha = 0.85f))
}

private fun uvIndexColor(uv: Float): Color = when {
    uv < 2.5f -> Color(0xFF4ADE80)  // Low (Green)
    uv < 5.5f -> Color(0xFFFACC15)  // Moderate (Yellow)
    uv < 7.5f -> Color(0xFFFB923C)  // High (Orange)
    uv < 10.5f -> Color(0xFFF87171) // Very High (Red)
    else -> Color(0xFFC084FC)       // Extreme 11+ (Violet)
}

/**
 * Matches WeatherYou's 10-day temperature bar (`WeatherGradient.kt` -> `toGradientList()`)
 * 1:1 so the Conditions chart curve & pill always align with the temperature range bar.
 */
private fun temperatureThermalColor(
    temp: Float,
    temperaturePreference: TemperaturePreference,
): Color {
    val c = when (temperaturePreference) {
        TemperaturePreference.METRIC -> temp
        TemperaturePreference.IMPERIAL -> (temp - 32f) * 5f / 9f
        TemperaturePreference.KELVIN -> temp - 273.15f
    }
    return when {
        c <= 0.0f -> Color(0xFF1A70F3)
        c <= 10.0f -> Color(0xFF5ACAF5)
        c <= 13.0f -> Color(0xFF8BCEB4)
        c <= 15.0f -> Color(0xFFA1D4A7)
        c <= 20.0f -> Color(0xFFD2D176)
        c <= 25.0f -> Color(0xFFCECC75)
        c <= 30.0f -> Color(0xFFFACC04)
        c <= 38.0f -> Color(0xFFFF820C)
        else -> Color(0xFFFE412C)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveTemperatureTypeSelector(
    selected: TemperatureType,
    accentColor: Color,
    onAccentColor: Color,
    unselectedBgColor: Color,
    unselectedFgColor: Color,
    borderColor: Color,
    onSelect: (TemperatureType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pressGroup = rememberExpressivePressGroupState()
    Surface(
        shape = CircleShape,
        color = unselectedBgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .selectableGroup()
                .padding(4.dp),
        ) {
            listOf(
                TemperatureType.Actual to stringResource(StringR.string.actual),
                TemperatureType.FeelsLike to stringResource(StringR.string.feels_like),
            ).forEachIndexed { index, (type, label) ->
                val isSelected = selected == type
                val interactionSource = remember { MutableInteractionSource() }
                pressGroup.TrackPress(index, interactionSource)
                val bg by animateColorAsState(
                    targetValue = if (isSelected) accentColor else Color.Transparent,
                    animationSpec = tween(240),
                    label = "tempTypeBg_${type.name}",
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) onAccentColor else unselectedFgColor.copy(alpha = 0.82f),
                    animationSpec = tween(240),
                    label = "tempTypeFg_${type.name}",
                )
                val corner by animateDpAsState(
                    targetValue = if (isSelected) 20.dp else 14.dp,
                    animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
                    label = "tempTypeCorner_${type.name}",
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .expressivePressWidth(
                            state = pressGroup,
                            index = index,
                            count = TemperatureType.entries.size,
                            expand = 14.dp,
                        )
                        .heightIn(min = 40.dp)
                        .focusRing(RoundedCornerShape(corner))
                        .clip(RoundedCornerShape(corner))
                        .background(bg)
                        .selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            onClick = { onSelect(type) },
                        )
                        .padding(vertical = 9.dp),
                ) {
                    Text(
                        text = label,
                        color = fg,
                        fontSize = 13.sp,
                        maxLines = 1,
                        softWrap = false,
                        // Keeps the label whole while the other option squeezes this one
                        modifier = Modifier
                            .wrapContentWidth(unbounded = true)
                            .padding(horizontal = 16.dp),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

/** Morphs a normalized chart curve into the next one, resampling when the point count differs. */
@Stable
private class ChartMorphState(initial: List<Float>) {
    private val progress = Animatable(1f)
    private var from = initial
    private var to = initial

    /** Curve to draw now; holds the previous shape until [morphTo] picks up a new [target]. */
    fun curve(target: List<Float>): List<Float> {
        val p = progress.value
        val start = if (target === to) from else displayed(p)
        val t = if (target === to) p else 0f
        return target.mapIndexed { i, end ->
            val begin = if (start.size == target.size) {
                start[i]
            } else {
                smoothCurveValueAt(start, i.toFloat() / target.lastIndex.coerceAtLeast(1))
            }
            begin + (end - begin) * t
        }
    }

    suspend fun morphTo(target: List<Float>) {
        if (target === to) return
        from = displayed(progress.value)
        progress.snapTo(0f)
        to = target
        progress.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = 260f))
    }

    private fun displayed(p: Float): List<Float> = to.mapIndexed { i, end ->
        val begin = if (from.size == to.size) {
            from[i]
        } else {
            smoothCurveValueAt(from, i.toFloat() / to.lastIndex.coerceAtLeast(1))
        }
        begin + (end - begin) * p
    }
}
