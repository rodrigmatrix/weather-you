package com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.ui.graphics.graphicsLayer
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveMoonSphere
import com.rodrigmatrix.weatheryou.components.expressive.displayName
import com.rodrigmatrix.weatheryou.components.expressive.illuminationPercent
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ExpressiveConditionPalette
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.expressiveConditionPalette
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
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
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import kotlin.math.roundToInt

private data class ExpressiveSheetPayload(
    val heroValue: String,
    val subtitle: String,
    val chartValues: List<Float>,
    val chartLabels: List<String>,
    val valueFormatter: (Float) -> String,
    val stat1Label: String,
    val stat1Value: String,
    val stat2Label: String,
    val stat2Value: String,
    val insightTitle: String,
    val insightBody: String,
)

/**
 * Fullscreen Blurred Material 3 Expressive Conditions Bottom Sheet (92% height).
 * Matches the approved prototype: unified Condition Switcher + Close top bar,
 * spring-morphing DaysSelector, emphasized Hero Readout, interactive scrubbable
 * Canvas chart with gliding ChartPopupHeader, 2-column quick stats, and Daily Summary.
 */
/**
 * 1:1 In-window synchronized spring-animated fullscreen blurred overlay.
 * Avoids Android ModalBottomSheet separate-window stutter and pairs directly
 * with WeatherDetailsScreen's animated 0dp->18dp background blur & 0.955x scale.
 */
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
    val sheetGlassColor by animateColorAsState(
        targetValue = palette.sheetGlass,
        animationSpec = tween(420),
        label = "sheetGlassColor",
    )
    val sheetBorderColor by animateColorAsState(
        targetValue = palette.sheetBorder,
        animationSpec = tween(420),
        label = "sheetBorderColor",
    )

    val clamped = progress.coerceIn(0f, 1f)
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        val fullHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val dismissInteraction = remember { MutableInteractionSource() }

        // Scrim backdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF080C16).copy(alpha = 0.40f * clamped))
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
                .graphicsLayer {
                    translationY = (1f - progress) * fullHeightPx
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
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        dragHandle = { },
        sheetState = bottomSheetState,
        shape = WeatherYouExpressiveTokens.SheetTopShape,
        tonalElevation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 16.dp else 0.dp,
        containerColor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Color(0x9E0E182C)
        } else {
            Color(0xF5111826)
        },
        scrimColor = Color(0x33080C16),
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
) {
    val weatherLocation = viewState.weatherLocation ?: return
    val day = viewState.day ?: return
    val context = LocalContext.current
    val basePalette = palette ?: remember(weatherLocation.currentCondition, weatherLocation.isDaylight) {
        expressiveConditionPalette(weatherLocation.currentCondition, weatherLocation.isDaylight)
    }
    val isCustomTheme = WeatherYouTheme.colorMode != ColorMode.Default
    val resolvedPalette = if (isCustomTheme) {
        basePalette.copy(
            accent = WeatherYouTheme.colorScheme.primary,
            onAccent = WeatherYouTheme.colorScheme.onPrimary,
            chartLine = WeatherYouTheme.colorScheme.primary,
            chartFillTop = WeatherYouTheme.colorScheme.primary,
        )
    } else {
        basePalette
    }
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
    val chartFillColor by animateColorAsState(
        targetValue = resolvedPalette.chartFillTop,
        animationSpec = tween(380),
        label = "sheetChartFill",
    )

    var expandedMenu by remember { androidx.compose.runtime.mutableStateOf(false) }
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
        location = weatherLocation,
        day = day,
        context = context,
    )

    var activePointIndex by remember(viewState.type, viewState.temperatureType, day.dateTime) {
        mutableIntStateOf((payload.chartValues.size / 2).coerceAtLeast(0))
    }

    Column(
        modifier = modifier
            .fillMaxHeight(0.92f)
            .verticalScroll(scrollState)
            .padding(bottom = 48.dp),
    ) {
        // 1. Unified M3E Top Bar: Condition Switcher Pill (left) + Circular Close (right)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Box {
                Surface(
                    onClick = { expandedMenu = !expandedMenu },
                    shape = CircleShape,
                    color = glassTileColor,
                    border = glassBorder,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    ) {
                        Icon(
                            imageVector = viewState.type.toMaterialIcon(),
                            contentDescription = viewState.type.getTitle(),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = viewState.type.getTitle(),
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(menuIconRotation),
                        )
                    }
                }

                DropdownMenu(
                    expanded = expandedMenu,
                    shape = RoundedCornerShape(22.dp),
                    containerColor = Color(0xF5141C2E),
                    onDismissRequest = { expandedMenu = false },
                ) {
                    ConditionType.entries.forEach { condition ->
                        val selected = condition == viewState.type
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = condition.getTitle(),
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) accentColor else Color.White,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = condition.toMaterialIcon(),
                                    contentDescription = condition.getTitle(),
                                    tint = if (selected) accentColor else Color.White.copy(alpha = 0.8f),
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
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    tint = Color.White,
                    contentDescription = "Close",
                    modifier = Modifier.padding(9.dp).size(18.dp),
                )
            }
        }

        // 2. Specialized Pages: Moon (Apple Weather style) & Sunrise/Sunset (Solar Horizon Arc)
        if (viewState.type == ConditionType.Moon) {
            ExpressiveMoonFullscreenContent(
                day = day,
                days = weatherLocation.days,
                onSelectDay = onClick,
                context = context,
            )
            return@Column
        }

        // Standard Condition & Sunrise/Sunset: Spring-Morphing DaysSelector Pill Strip
        ExpressiveDaysSelector(
            selectedDay = day,
            days = weatherLocation.days,
            accentColor = accentColor,
            onAccentColor = onAccentColor,
            onClick = onClick,
        )

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(
            color = Color(0x22FFFFFF),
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
                    color = Color(0xB8EBF4FF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(4.dp))
            Crossfade(targetState = payload.heroValue, label = "sheetHeroVal") { valText ->
                Text(
                    text = valText,
                    color = Color.White,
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
                color = Color(0xCCEBF4FF),
                fontSize = 13.sp,
            )

            // Actual / Feels Like M3E Segmented Toggle Pill (Conditions only)
            if (viewState.type == ConditionType.Conditions) {
                Spacer(Modifier.height(14.dp))
                ExpressiveTemperatureTypeSelector(
                    selected = viewState.temperatureType,
                    accentColor = accentColor,
                    onAccentColor = onAccentColor,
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

                    // Gliding Semantic-Colored ChartPopupHeader Pill
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp),
                    ) {
                        val maxOffsetPx = (constraints.maxWidth - 110.dp.value * 2.5f).coerceAtLeast(0f)
                        val clampedFraction = animatedFraction.coerceIn(0.08f, 0.92f)
                        val xPx = ((constraints.maxWidth * clampedFraction) - 48.dp.value * 2f)
                            .coerceIn(0f, maxOffsetPx)
                        Surface(
                            shape = CircleShape,
                            color = activePointAccent,
                            modifier = Modifier.offset { IntOffset(xPx.roundToInt(), 0) },
                        ) {
                            Text(
                                text = "${payload.chartLabels[safeIdx]} · ${payload.valueFormatter(activeValue)}",
                                color = activePointOnAccent,
                                style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Animated Draw Progress
                    val drawProgress = remember(viewState.type, day.dateTime) { Animatable(0f) }
                    val drawSpec = WeatherYouExpressiveTokens.defaultSpatialSpec<Float>()
                    LaunchedEffect(viewState.type, day.dateTime) {
                        drawProgress.animateTo(1f, animationSpec = drawSpec)
                    }

                    val minV = payload.chartValues.minOrNull() ?: 0f
                    val maxV = payload.chartValues.maxOrNull() ?: 1f
                    val span = (maxV - minV).takeIf { it > 0.01f } ?: 1f

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .pointerInput(payload.chartValues) {
                                detectTapGestures { offset ->
                                    val idx = ((offset.x / size.width) * payload.chartValues.lastIndex)
                                        .roundToInt()
                                        .coerceIn(0, payload.chartValues.lastIndex)
                                    activePointIndex = idx
                                }
                            }
                            .pointerInput(payload.chartValues) {
                                detectHorizontalDragGestures { change, _ ->
                                    val idx = ((change.position.x / size.width) * payload.chartValues.lastIndex)
                                        .roundToInt()
                                        .coerceIn(0, payload.chartValues.lastIndex)
                                    activePointIndex = idx
                                }
                            },
                    ) {
                        val padX = 12.dp.toPx()
                        val padTop = 12.dp.toPx()
                        val padBot = 10.dp.toPx()
                        val usableW = size.width - padX * 2f
                        val usableH = size.height - padTop - padBot
                        val count = payload.chartValues.size

                        val points = payload.chartValues.mapIndexed { i, v ->
                            val x = padX + (i.toFloat() / (count - 1).coerceAtLeast(1)) * usableW
                            val norm = (v - minV) / span
                            val y = padTop + (1f - norm) * usableH
                            Offset(x, y)
                        }

                        // Vertical dashed hairline at active scrubbed point
                        val guideX = padX + animatedFraction * usableW
                        drawLine(
                            color = Color.White.copy(alpha = 0.30f),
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

                        // Data points (only draw active ring + subtle markers so 24h curve stays clean)
                        points.forEachIndexed { idx, pt ->
                            val isActive = idx == safeIdx
                            val ptColor = semanticValueColor(
                                type = viewState.type,
                                value = payload.chartValues[idx],
                                fallback = chartLineColor,
                            )
                            if (isActive) {
                                drawCircle(
                                    color = ptColor.copy(alpha = 0.32f),
                                    radius = 10.dp.toPx(),
                                    center = pt,
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 5.5.dp.toPx(),
                                    center = pt,
                                )
                                drawCircle(
                                    color = ptColor,
                                    radius = 3.dp.toPx(),
                                    center = pt,
                                )
                            } else if (count <= 14 || idx % 2 == 0) {
                                drawCircle(
                                    color = ptColor,
                                    radius = 2.6.dp.toPx(),
                                    center = pt,
                                )
                            }
                        }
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
                                color = Color(0xA6EBF4FF),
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
                        color = Color(0xB8EBF4FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = payload.stat1Value,
                        color = Color.White,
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
                        color = Color(0xB8EBF4FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = payload.stat2Value,
                        color = Color.White,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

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
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = payload.insightBody,
                    color = Color(0xCCEBF4FF),
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@Composable
private fun buildExpressiveSheetPayload(
    type: ConditionType,
    temperatureType: TemperatureType,
    location: WeatherLocation,
    day: WeatherDay,
    context: android.content.Context,
): ExpressiveSheetPayload {
    val hours = day.hours.ifEmpty { location.hours }.take(24)
    val labels = if (hours.isNotEmpty()) {
        hours.map { it.dateTime.getHourString(context) }
    } else {
        listOf("00h", "04h", "08h", "12h", "16h", "20h")
    }

    return when (type) {
        ConditionType.UvIndex -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.uvIndex.toFloat() }
            else listOf(0f, 1f, 3f, location.uvIndex.toFloat(), 4f, 1f)
            val peak = (vals.maxOrNull() ?: location.uvIndex.toFloat()).roundToInt()
            ExpressiveSheetPayload(
                heroValue = "$peak UV",
                subtitle = if (peak >= 6) "High · Sun protection recommended" else "Low to Moderate UV today",
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { "${it.roundToInt()} UV" },
                stat1Label = "Peak Index",
                stat1Value = "$peak",
                stat2Label = "Current UV",
                stat2Value = "${location.uvIndex.roundToInt()}",
                insightTitle = "Daily UV Summary",
                insightBody = "UV intensity peaks around solar noon. Shade and SPF protection are advised during midday hours.",
            )
        }
        ConditionType.Wind -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.windSpeed.toFloat() }
            else listOf(10f, 14f, 18f, location.windSpeed.toFloat(), 16f, 12f)
            ExpressiveSheetPayload(
                heroValue = location.windSpeed.speedString(),
                subtitle = "${location.windDirection.windDirectionIndicator()} · Gusts ${location.windGust.speedString()}",
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { "${it.roundToInt()} km/h" },
                stat1Label = "Direction",
                stat1Value = location.windDirection.windDirectionIndicator(),
                stat2Label = "Max Gusts",
                stat2Value = location.windGust.speedString(),
                insightTitle = "Wind & Gust Pattern",
                insightBody = "Breezes remain steady through the afternoon before easing into the evening.",
            )
        }
        ConditionType.Precipitation -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.precipitationProbability.toFloat() }
            else listOf(10f, 25f, 45f, day.precipitationProbability.toFloat(), 30f, 15f)
            ExpressiveSheetPayload(
                heroValue = day.precipitationProbability.percentageString(),
                subtitle = "Expected precipitation chance today",
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { "${it.roundToInt()}%" },
                stat1Label = "Rain Chance",
                stat1Value = day.precipitationProbability.percentageString(),
                stat2Label = "Humidity",
                stat2Value = location.humidity.percentageString(),
                insightTitle = "Precipitation Outlook",
                insightBody = "Scrub along the hourly curve above to inspect when rain probability peaks across the day.",
            )
        }
        ConditionType.Humidity -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.humidity.toFloat() }
            else listOf(62f, 66f, 70f, location.humidity.toFloat(), 68f, 64f)
            ExpressiveSheetPayload(
                heroValue = location.humidity.percentageString(),
                subtitle = "Dew point ${location.dewPoint.temperatureString()}",
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { "${it.roundToInt()}%" },
                stat1Label = "Dew Point",
                stat1Value = location.dewPoint.temperatureString(),
                stat2Label = "Average",
                stat2Value = "${vals.average().roundToInt()}%",
                insightTitle = "Humidity & Comfort",
                insightBody = "Relative humidity tracks inversely with afternoon warmth and rises slightly overnight.",
            )
        }
        ConditionType.Pressure -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.pressure.toFloat() }
            else listOf(1012f, 1013f, 1014f, location.pressure.toFloat(), 1014f, 1015f)
            ExpressiveSheetPayload(
                heroValue = "${location.pressure.pressureString()} ${location.pressure.pressureUnitString()}",
                subtitle = "Trend: ${location.pressureTrend.name}",
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { "${it.roundToInt()}" },
                stat1Label = "Trend",
                stat1Value = location.pressureTrend.name,
                stat2Label = "Current",
                stat2Value = location.pressure.pressureString(),
                insightTitle = "Barometric Pressure",
                insightBody = "Atmospheric pressure trend indicates stable weather transitions over the next several hours.",
            )
        }
        ConditionType.Visibility -> {
            val vals = if (hours.isNotEmpty()) hours.map { it.visibility.toFloat() }
            else listOf(10f, 10f, 9f, location.visibility.toFloat(), 10f, 10f)
            ExpressiveSheetPayload(
                heroValue = "${location.visibility.roundToInt()} km",
                subtitle = "Cloud cover ${location.cloudCover.percentageString()}",
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { "${it.roundToInt()} km" },
                stat1Label = "Cloud Cover",
                stat1Value = location.cloudCover.percentageString(),
                stat2Label = "Clarity",
                stat2Value = if (location.visibility >= 10.0) "Clear" else "Reduced",
                insightTitle = "Atmospheric Clarity",
                insightBody = "Horizontal visibility stays clear across most of the day with minor reductions during showers.",
            )
        }
        ConditionType.SunriseSunset -> {
            val vals = listOf(0f, 22f, 58f, 92f, 100f, 76f, 34f, 0f)
            val sunLabels = listOf("05h", "07h", "10h", "12h", "14h", "16h", "18h", "20h")
            ExpressiveSheetPayload(
                heroValue = day.sunset.getHourWithMinutesString(context),
                subtitle = "Sunrise ${day.sunrise.getHourWithMinutesString(context)}",
                chartValues = vals,
                chartLabels = sunLabels,
                valueFormatter = { "${it.roundToInt()}%" },
                stat1Label = "Sunrise",
                stat1Value = day.sunrise.getHourWithMinutesString(context),
                stat2Label = "Sunset",
                stat2Value = day.sunset.getHourWithMinutesString(context),
                insightTitle = "Daylight Arc",
                insightBody = "Golden hour begins roughly 35 minutes before sunset.",
            )
        }
        ConditionType.Moon -> {
            ExpressiveSheetPayload(
                heroValue = day.moonPhase.displayName(),
                subtitle = "${day.moonPhase.illuminationPercent()}% illuminated",
                chartValues = emptyList(),
                chartLabels = emptyList(),
                valueFormatter = { "" },
                stat1Label = "Moonrise",
                stat1Value = day.moonrise?.getHourWithMinutesString(context) ?: "—",
                stat2Label = "Moonset",
                stat2Value = day.moonset?.getHourWithMinutesString(context) ?: "—",
                insightTitle = "Lunar Phase",
                insightBody = "Moon phase details for ${day.dateTime.getFullDate()}.",
            )
        }
        ConditionType.Conditions -> {
            val isFeelsLike = temperatureType == TemperatureType.FeelsLike
            val vals = if (hours.isNotEmpty()) {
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
            val heroText = if (isFeelsLike) {
                val maxFl = (vals.maxOrNull() ?: location.feelsLike.toFloat()).toDouble()
                val minFl = (vals.minOrNull() ?: location.feelsLike.toFloat()).toDouble()
                "${maxFl.temperatureString()} / ${minFl.temperatureString()}"
            } else {
                "${day.maxTemperature.temperatureString()} / ${day.minTemperature.temperatureString()}"
            }
            ExpressiveSheetPayload(
                heroValue = heroText,
                subtitle = if (isFeelsLike) {
                    "Apparent temperature · Actual ${location.currentWeather.temperatureString()}"
                } else {
                    "Rain chance ${day.precipitationProbability.percentageString()} · Wind ${day.windSpeed.speedString()}"
                },
                chartValues = vals,
                chartLabels = labels,
                valueFormatter = { "${it.roundToInt()}°" },
                stat1Label = if (isFeelsLike) "Actual Now" else "Feels Like",
                stat1Value = if (isFeelsLike) location.currentWeather.temperatureString() else location.feelsLike.temperatureString(),
                stat2Label = "Rain Chance",
                stat2Value = day.precipitationProbability.percentageString(),
                insightTitle = if (isFeelsLike) "Feels Like Summary" else "Daily Summary",
                insightBody = if (isFeelsLike) {
                    "Apparent temperature accounts for humidity (${location.humidity.percentageString()}) and wind (${day.windSpeed.speedString()})."
                } else {
                    "Highs near ${day.maxTemperature.temperatureString()} and lows around ${day.minTemperature.temperatureString()} with winds near ${day.windSpeed.speedString()}."
                },
            )
        }
    }
}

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
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
            )
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = day.dateTime.getFullDate(),
            color = Color(0xCCEBF4FF),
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
                            color = Color.White.copy(alpha = if (isMajor) 0.85f else 0.28f),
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
                    drawPath(path = tri, color = Color.White)
                }

                Spacer(Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    days.take(5).forEachIndexed { idx, d ->
                        val active = idx == selectedIdx
                        Text(
                            text = if (idx == 0) "TODAY" else d.dateTime.getDayString().uppercase(),
                            color = if (active) Color.White else Color(0x99EBF4FF),
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onSelectDay(d) }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // Apple-Weather-style Hairline-Divided Lunar Metric Rows
        MoonDetailRow(label = "Illumination", value = "${day.moonPhase.illuminationPercent()}%")
        MoonDetailRow(
            label = "Moonset",
            value = day.moonset?.getHourWithMinutesString(context) ?: "—",
        )
        MoonDetailRow(
            label = "Moonrise",
            value = day.moonrise?.getHourWithMinutesString(context) ?: "—",
        )
        MoonDetailRow(label = "Next Full Moon", value = "$daysToFull DAYS")
        MoonDetailRow(label = "Distance", value = "357,065 km", showDivider = false)

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MoonDetailRow(
    label: String,
    value: String,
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
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = value,
                color = Color.White,
                style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
        if (showDivider) {
            HorizontalDivider(color = Color(0x24FFFFFF))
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
    onClick: (WeatherDay) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        items(days) { item ->
            val isSelected = item == selectedDay
            val cornerRadius by animateDpAsState(
                targetValue = if (isSelected) 24.dp else 14.dp,
                animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
                label = "dayChipRadius",
            )
            val bgColor = if (isSelected) accentColor else Color(0x22FFFFFF)
            val fgColor = if (isSelected) onAccentColor else Color.White

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .width(54.dp)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(bgColor)
                    .clickable { onClick(item) }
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
    fallback: Color,
): Color = when (type) {
    ConditionType.UvIndex -> uvIndexColor(value)
    ConditionType.Conditions -> temperatureThermalColor(value)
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
            semanticValueColor(type, v, fallbackLine)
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
private fun temperatureThermalColor(temp: Float): Color {
    val c = if (temp > 52f) (temp - 32f) * 5f / 9f else temp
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
    onSelect: (TemperatureType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = Color(0x22FFFFFF),
        border = BorderStroke(1.dp, Color(0x28FFFFFF)),
        modifier = modifier,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(4.dp),
        ) {
            listOf(
                TemperatureType.Actual to "Actual",
                TemperatureType.FeelsLike to "Feels Like",
            ).forEach { (type, label) ->
                val isSelected = selected == type
                val bg by animateColorAsState(
                    targetValue = if (isSelected) accentColor else Color.Transparent,
                    animationSpec = tween(240),
                    label = "tempTypeBg_${type.name}",
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) onAccentColor else Color.White.copy(alpha = 0.82f),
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
                        .clip(RoundedCornerShape(corner))
                        .background(bg)
                        .clickable { onSelect(type) }
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = label,
                        color = fg,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}
