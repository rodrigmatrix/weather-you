package com.rodrigmatrix.weatheryou.components.expressive

import java.util.Locale
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.draw.scale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.WeatherIcon
import com.rodrigmatrix.weatheryou.components.extensions.toGradientList
import com.rodrigmatrix.weatheryou.components.rememberedWhenFocused
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouSpacing
import com.rodrigmatrix.weatheryou.components.theme.outdent
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.extensions.convertSpeed
import com.rodrigmatrix.weatheryou.core.extensions.getDayString
import com.rodrigmatrix.weatheryou.core.extensions.getHourString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.precipitationString
import com.rodrigmatrix.weatheryou.core.extensions.speedString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.NextHourForecast
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.weathericons.R as IconsR
import kotlin.math.abs
import kotlinx.coroutines.delay

/**
 * Synchronized 3-mode forecast lens shared between [ExpressiveHourlyForecastCard]
 * and [ExpressiveTenDayForecastCard].
 */
enum class ExpressiveForecastLens {
    Conditions,
    Precipitation,
    Wind,
}

/**
 * Expressive 12-bar animated next-hour precipitation wave.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveNextHourRainCard(
    nextHourForecast: NextHourForecast,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val accentColor = WeatherYouExpressiveTokens.accentColor()

    // Bucket up to 60 minutes into 12 bars
    val minutes = nextHourForecast.minutes
    val buckets = remember(minutes) {
        if (minutes.isEmpty()) {
            List(12) { 0.12f }
        } else {
            val chunkSize = (minutes.size / 12).coerceAtLeast(1)
            List(12) { idx ->
                val slice = minutes.drop(idx * chunkSize).take(chunkSize)
                val maxChance = slice.maxOfOrNull { it.precipitationChance } ?: 0.0
                val maxIntensity = slice.maxOfOrNull { it.precipitationIntensity } ?: 0.0
                val normalized = when {
                    maxIntensity > 0.0 -> (maxIntensity / 6.0).toFloat().coerceIn(0.18f, 1f)
                    maxChance > 0.0 -> maxChance.toFloat().coerceIn(0.12f, 1f)
                    else -> 0.10f
                }
                normalized
            }
        }
    }

    val rainColor = WeatherYouExpressiveTokens.rainColor()
    var animateBars by remember { mutableStateOf(false) }
    LaunchedEffect(buckets) { animateBars = true }

    ExpressiveWeatherCard(
        onClick = onClick,
        modifier = modifier,
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.next_hour_precipitation),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = WeatherYouExpressiveTokens.headerIconColor(),
                    modifier = Modifier.size(15.dp),
                )
            },
            trailingAction = {
                val summaryText = stringResource(
                    nextHourConditionLabel(nextHourForecast.summary.firstOrNull()?.condition),
                )
                Text(
                    text = summaryText,
                    color = accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            },
        )

        Spacer(Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
        ) {
            buckets.forEachIndexed { index, targetFraction ->
                var barVisible by remember(buckets) { mutableStateOf(false) }
                LaunchedEffect(buckets) {
                    delay(index * 28L)
                    barVisible = true
                }
                val animatedFraction by animateFloatAsState(
                    targetValue = if (barVisible) targetFraction else 0.10f,
                    animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
                    label = "rainBar_$index",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(animatedFraction.coerceIn(0.10f, 1f))
                        .clip(CircleShape)
                        .background(
                            rainColor.copy(
                                alpha = if (targetFraction < 0.25f) 0.35f else 0.92f,
                            ),
                        ),
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            listOf(
                stringResource(DomainR.string.next_hour_now),
                stringResource(DomainR.string.minutes_x, 20),
                stringResource(DomainR.string.minutes_x, 40),
                stringResource(DomainR.string.minutes_x, 60),
            ).forEach { label ->
                Text(
                    text = label,
                    color = mutedColor,
                    style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 10.sp),
                )
            }
        }
    }
}

/**
 * Material 3 Expressive Hourly Forecast card with a synchronized 3-mode Forecast Lens
 * (`Conditions` · `Precipitation` · `Wind`), WeatherYou's live Lottie [WeatherIcon]s,
 * and spring-morphing active hour pill.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveHourlyForecastCard(
    hoursList: List<WeatherHour>,
    selectedIndex: Int = 0,
    onHourSelected: (Int) -> Unit = { },
    onDetailsClick: () -> Unit,
    modifier: Modifier = Modifier,
    alwaysStaticIcons: Boolean = false,
    lens: ExpressiveForecastLens = ExpressiveForecastLens.Conditions,
    onLensChange: (ExpressiveForecastLens) -> Unit = { },
    /** The title that opens the chart, and the lens buttons. */
    showHeader: Boolean = true,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    if (hoursList.isEmpty()) return
    val context = LocalContext.current
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val accentColor = WeatherYouExpressiveTokens.accentColor()
    val highlightColor = WeatherYouExpressiveTokens.cardHighlightColor()
    val trackColor = WeatherYouExpressiveTokens.trackColor()
    val selectedColor = WeatherYouExpressiveTokens.selectedContainerColor()
    val selectedContentColor = WeatherYouExpressiveTokens.selectedContentColor()
    val rainColor = WeatherYouExpressiveTokens.rainColor()
    val isSkyActive = WeatherYouExpressiveTokens.isSkyBackdropActive()
    val isLightSurface = WeatherYouExpressiveTokens.isLightSurface()

    val hourlyListState = rememberLazyListState()
    // Keep the selected hour on screen, e.g. when a refresh resets the preview back to "Now"
    LaunchedEffect(selectedIndex) {
        val layout = hourlyListState.layoutInfo
        val slot = layout.visibleItemsInfo.firstOrNull { it.index == selectedIndex }
        val isFullyVisible = slot != null &&
            slot.offset >= layout.viewportStartOffset &&
            slot.offset + slot.size <= layout.viewportEndOffset
        if (layout.visibleItemsInfo.isNotEmpty() && !isFullyVisible) {
            hourlyListState.animateScrollToItem((selectedIndex - 1).coerceAtLeast(0))
        }
    }
    val hourlyTemps = remember(hoursList) { hoursList.map { it.temperature } }
    val maxWind = remember(hoursList) {
        (hoursList.maxOfOrNull { it.windSpeed } ?: 30.0).coerceAtLeast(15.0)
    }

    ExpressiveWeatherCard(
        modifier = modifier,
    ) {
        val headerInteractionSource = remember { MutableInteractionSource() }
        val isHeaderFocused by headerInteractionSource.collectIsFocusedAsState()
        val headerScale by animateFloatAsState(
            targetValue = if (isHeaderFocused) 1.02f else 1f,
            animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
            label = "hourlyHeaderFocusScale",
        )
        val headerShape = RoundedCornerShape(16.dp)

        if (showHeader) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .outdent(
                            start = WeatherYouSpacing.HighlightHorizontal,
                            vertical = WeatherYouSpacing.HighlightVertical,
                        )
                        .rememberedWhenFocused()
                        .graphicsLayer {
                            scaleX = headerScale
                            scaleY = headerScale
                        }
                        .clip(headerShape)
                        .then(
                            if (isHeaderFocused) {
                                Modifier
                                    .background(accentColor.copy(alpha = 0.12f))
                                    .border(2.dp, accentColor.copy(alpha = 0.92f), headerShape)
                            } else {
                                Modifier
                            },
                        )
                        .clickable(
                            interactionSource = headerInteractionSource,
                            indication = if (isHeaderFocused) null else LocalIndication.current,
                            onClickLabel = stringResource(DomainR.string.open_chart),
                            onClick = onDetailsClick,
                        )
                        .padding(
                            horizontal = WeatherYouSpacing.HighlightHorizontal,
                            vertical = WeatherYouSpacing.HighlightVertical,
                        ),
                ) {
                    AnimatedContent(
                        targetState = lens,
                        transitionSpec = {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                        },
                        label = "hourlyLensHeader",
                    ) { activeLens ->
                        val (title, subtitle) = when (activeLens) {
                            ExpressiveForecastLens.Conditions ->
                                stringResource(DomainR.string.conditions) to stringResource(DomainR.string.temperature_unit)
                            ExpressiveForecastLens.Precipitation ->
                                stringResource(DomainR.string.precipitation) to stringResource(DomainR.string.chance_of_precipitation_title)
                            ExpressiveForecastLens.Wind ->
                                stringResource(DomainR.string.wind) to stringResource(DomainR.string.wind_speed_unit)
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = WeatherYouExpressiveTokens.headerIconColor(),
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(WeatherYouSpacing.HeaderIconGap))
                                Text(
                                    text = title,
                                    color = primaryColor,
                                    style = WeatherYouExpressiveTokens.SectionTitleStyle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = mutedColor,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = subtitle,
                                color = mutedColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                ExpressiveForecastLensSwitcher(
                    selected = lens,
                    onSelect = onLensChange,
                )
            }

            Spacer(Modifier.height(WeatherYouSpacing.HeaderBottom))
        }

        // Connected trend curve aligned 1:1 with the visible hourly column centers
        val slotWidthDp = 62.dp
        val slotSpacingDp = 6.dp
        val slotPressExpand = 14.dp
        val slotCount = hoursList.size
        val slotPressGroup = rememberExpressivePressGroupState()
        // Leading edge arrives first, trailing edge catches up: the pill stretches toward its target
        val pillLead = animateFloatAsState(
            targetValue = selectedIndex.toFloat(),
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 620f),
            label = "hourPillLead",
        )
        val pillTrail = animateFloatAsState(
            targetValue = selectedIndex.toFloat(),
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 230f),
            label = "hourPillTrail",
        )
        AnimatedVisibility(
            visible = lens == ExpressiveForecastLens.Conditions && hourlyTemps.size >= 2,
            enter = expandVertically(WeatherYouExpressiveTokens.defaultSpatialSpec()) + fadeIn(),
            exit = shrinkVertically(WeatherYouExpressiveTokens.defaultSpatialSpec()) + fadeOut(),
        ) {
            Column {
            val minT = remember(hourlyTemps) { hourlyTemps.minOrNull() ?: 0.0 }
            val maxT = remember(hourlyTemps) { hourlyTemps.maxOrNull() ?: 1.0 }
            val span = (maxT - minT).takeIf { it > 0.1 } ?: 1.0
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    // The curve is drawn from left to right, the hours follow the language.
                    .scale(scaleX = if (isRtl) -1f else 1f, scaleY = 1f)
                    .clipToBounds(),
            ) {
                val itemWidthPx = slotWidthDp.toPx()
                val stridePx = (slotWidthDp + slotSpacingDp).toPx()
                val expandPx = slotPressExpand.toPx()
                val firstVisible = hourlyListState.firstVisibleItemIndex
                val scrollOffsetPx = firstVisible * stridePx +
                    slotPressGroup.edgeShift(firstVisible, slotCount, expandPx) +
                    hourlyListState.firstVisibleItemScrollOffset
                // Hours shift while one of them is pressed; keep the curve over their centers
                fun centerShift(position: Float) = (
                    slotPressGroup.edgeShift(position, slotCount, expandPx) +
                        slotPressGroup.edgeShift(position + 1f, slotCount, expandPx)
                    ) / 2f
                val verticalPad = 5.dp.toPx()
                val usableHeight = (size.height - verticalPad * 2f).coerceAtLeast(1f)

                val points = hourlyTemps.mapIndexed { idx, temp ->
                    val normalized = ((temp - minT) / span).toFloat()
                    Offset(
                        x = idx * stridePx + itemWidthPx / 2f + centerShift(idx.toFloat()) - scrollOffsetPx,
                        y = size.height - verticalPad - normalized * usableHeight,
                    )
                }
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                drawPath(
                    path = path,
                    color = accentColor,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
                )
                points.forEach { pt ->
                    if (pt.x in -12.dp.toPx()..(size.width + 12.dp.toPx())) {
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.55f),
                            radius = 2.2.dp.toPx(),
                            center = pt,
                        )
                    }
                }
                // Selected marker rides the curve between hours
                val markerIndex = pillLead.value.coerceIn(0f, points.lastIndex.toFloat())
                val marker = Offset(
                    x = markerIndex * stridePx + itemWidthPx / 2f + centerShift(markerIndex) - scrollOffsetPx,
                    y = smoothCurveValueAt(points.map { it.y }, markerIndex / points.lastIndex),
                )
                drawCircle(color = accentColor.copy(alpha = 0.28f), radius = 7.dp.toPx(), center = marker)
                drawCircle(color = accentColor, radius = 4.dp.toPx(), center = marker)
            }
            Spacer(Modifier.height(6.dp))
            }
        }

        LazyRow(
            state = hourlyListState,
            horizontalArrangement = Arrangement.spacedBy(slotSpacingDp),
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds()
                .drawBehind {
                    val stridePx = (slotWidthDp + slotSpacingDp).toPx()
                    val expandPx = slotPressExpand.toPx()
                    val firstVisible = hourlyListState.firstVisibleItemIndex
                    val scrollPx = firstVisible * stridePx +
                        slotPressGroup.edgeShift(firstVisible, slotCount, expandPx) +
                        hourlyListState.firstVisibleItemScrollOffset
                    val from = minOf(pillLead.value, pillTrail.value)
                    val stretch = abs(pillLead.value - pillTrail.value)
                    val startShift = slotPressGroup.edgeShift(from, slotCount, expandPx)
                    val endShift = slotPressGroup.edgeShift(from + stretch + 1f, slotCount, expandPx)
                    val pillWidth = slotWidthDp.toPx() + stretch * stridePx + endShift - startShift
                    val start = from * stridePx + startShift - scrollPx
                    // Thins slightly while stretched, like a droplet being pulled
                    val inset = stretch.coerceAtMost(3f) * 3.dp.toPx()
                    val pillHeight = size.height - inset * 2f
                    drawRoundRect(
                        color = selectedColor,
                        topLeft = Offset(
                            x = if (layoutDirection == LayoutDirection.Rtl) size.width - start - pillWidth else start,
                            y = inset,
                        ),
                        size = Size(pillWidth, pillHeight),
                        cornerRadius = CornerRadius(24.dp.toPx()),
                    )
                },
        ) {
            itemsIndexed(hoursList) { index, hour ->
                val isSelected = index == selectedIndex
                val slotInteractionSource = remember { MutableInteractionSource() }
                val isSlotFocused by slotInteractionSource.collectIsFocusedAsState()
                slotPressGroup.TrackPress(index, slotInteractionSource)
                val slotShape = RoundedCornerShape(24.dp)
                val slotContentColor by animateColorAsState(
                    targetValue = if (isSelected) selectedContentColor else primaryColor,
                    animationSpec = tween(220),
                    label = "hourSlotContent_$index",
                )
                // The solid pill needs its own rain and track colours. Glass does not.
                val isOnSolidPill = isSelected && !isSkyActive
                val slotRainColor = if (isOnSolidPill) selectedContentColor else rainColor
                val slotTrackColor = if (isOnSolidPill) selectedContentColor.copy(alpha = 0.16f) else trackColor
                val pillBg = if (isSlotFocused && !isSelected) {
                    highlightColor.softened()
                } else {
                    Color.Transparent
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .expressivePressWidth(
                            state = slotPressGroup,
                            index = index,
                            count = slotCount,
                            expand = slotPressExpand,
                            baseWidth = slotWidthDp,
                        )
                        // No growing on focus: the row clips its hours, which would cut the border.
                        .clip(slotShape)
                        .background(pillBg)
                        .drawBehind {
                            val press = slotPressGroup.press(index).coerceIn(0f, 1f)
                            if (!isSelected && press > 0f) {
                                drawRect(highlightColor, alpha = 0.6f * press)
                            }
                        }
                        .then(
                            when {
                                !isSlotFocused -> Modifier
                                isOnSolidPill -> Modifier.insetFocusRing(selectedContentColor)
                                else -> Modifier.border(2.dp, accentColor.copy(alpha = 0.92f), slotShape)
                            },
                        )
                        .clickable(
                            interactionSource = slotInteractionSource,
                            // The border shows the focus. The ripple's own tint would hide the text.
                            indication = if (isSlotFocused) null else ripple(color = primaryColor),
                        ) { onHourSelected(index) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                ) {
                    Text(
                        text = if (index == 0) stringResource(DomainR.string.now) else hour.dateTime.getHourString(context),
                        color = if (isSelected) slotContentColor else mutedColor,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                    )

                    AnimatedContent(
                        targetState = lens,
                        transitionSpec = {
                            // Wave across the visible hours when the lens changes
                            val wave = (index - hourlyListState.firstVisibleItemIndex).coerceIn(0, 7) * 28
                            (
                                fadeIn(tween(200, delayMillis = wave)) +
                                    scaleIn(
                                        initialScale = 0.6f,
                                        animationSpec = tween(380, delayMillis = wave, easing = ExpressiveOvershootEasing),
                                    )
                                ) togetherWith
                                (fadeOut(tween(150)) + scaleOut(targetScale = 0.92f, animationSpec = tween(150)))
                        },
                        label = "hourlyCellLens_$index",
                    ) { activeLens ->
                        when (activeLens) {
                            ExpressiveForecastLens.Conditions -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    WeatherIcon(
                                        weatherCondition = hour.weatherCondition,
                                        isDaylight = hour.isDaylight,
                                        alwaysStatic = alwaysStaticIcons,
                                        onSky = isSkyActive || isSelected,
                                        modifier = Modifier.size(34.dp),
                                    )
                                    Text(
                                        text = hour.temperature.temperatureString(),
                                        color = slotContentColor,
                                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                    if (hour.precipitationProbability >= 20.0) {
                                        Text(
                                            text = hour.precipitationProbability.percentageString(),
                                            color = slotRainColor,
                                            style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 10.sp),
                                        )
                                    }
                                }
                            }

                            ExpressiveForecastLens.Precipitation -> {
                                val probFrac = (hour.precipitationProbability / 100.0).toFloat().coerceIn(0f, 1f)
                                val intensityFrac = if (hour.precipitationIntensity > 0.0) {
                                    (hour.precipitationIntensity / 8.0).toFloat().coerceIn(0.18f, 1f)
                                } else {
                                    probFrac
                                }
                                val barFrac by animateFloatAsState(
                                    targetValue = intensityFrac.coerceAtLeast(0.08f),
                                    animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
                                    label = "hourlyRainBar_$index",
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.BottomCenter,
                                        modifier = Modifier
                                            .width(14.dp)
                                            .height(38.dp)
                                            .clip(CircleShape)
                                            .background(slotTrackColor),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight(barFrac)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = if (probFrac > 0.05f) {
                                                            listOf(slotRainColor, if (isOnSolidPill) slotRainColor else slotRainColor.copy(alpha = 0.82f))
                                                        } else {
                                                            listOf(slotRainColor.copy(alpha = 0.27f), slotRainColor.copy(alpha = 0.13f))
                                                        },
                                                    ),
                                                ),
                                        )
                                    }
                                    Text(
                                        text = hour.precipitationProbability.percentageString(),
                                        color = if (hour.precipitationProbability >= 20.0) {
                                            slotRainColor
                                        } else if (isOnSolidPill) {
                                            selectedContentColor
                                        } else {
                                            mutedColor
                                        },
                                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    )
                                }
                            }

                            ExpressiveForecastLens.Wind -> {
                                val windFrac = (hour.windSpeed / maxWind).toFloat().coerceIn(0.12f, 1f)
                                val windColor = if (isOnSolidPill) {
                                    selectedContentColor
                                } else {
                                    windSpeedColor(hour.windSpeed, isLightSurface)
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Navigation,
                                        contentDescription = null,
                                        tint = windColor,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .rotate(hour.windDirection.toFloat()),
                                    )
                                    Text(
                                        text = hour.windSpeed.speedString(),
                                        color = slotContentColor,
                                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        maxLines = 1,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(34.dp)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(slotTrackColor),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(windFrac)
                                                .fillMaxHeight()
                                                .clip(CircleShape)
                                                .background(windColor),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact 3-icon Material 3 Expressive segmented lens switcher (`Conditions` · `Precipitation` · `Wind`).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveForecastLensSwitcher(
    selected: ExpressiveForecastLens,
    onSelect: (ExpressiveForecastLens) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val accentColor = WeatherYouExpressiveTokens.accentColor()
    val isSkyActive = WeatherYouExpressiveTokens.isSkyBackdropActive()
    val onPrimaryColor = WeatherYouTheme.colorScheme.onPrimary
    val pressGroup = rememberExpressivePressGroupState()
    val lensCount = ExpressiveForecastLens.entries.size
    val pressExpand = 12.dp
    val thumbLead = animateFloatAsState(
        targetValue = selected.ordinal.toFloat(),
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 700f),
        label = "lensThumbLead",
    )
    val thumbTrail = animateFloatAsState(
        targetValue = selected.ordinal.toFloat(),
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 260f),
        label = "lensThumbTrail",
    )
    val thumbColor = animateColorAsState(
        targetValue = when (selected) {
            ExpressiveForecastLens.Conditions -> accentColor
            ExpressiveForecastLens.Precipitation -> Color(0xFF38BDF8)
            ExpressiveForecastLens.Wind -> Color(0xFF2DD4BF)
        },
        animationSpec = tween(260),
        label = "lensThumbColor",
    )

    Surface(
        shape = CircleShape,
        color = WeatherYouExpressiveTokens.trackColor(),
        border = BorderStroke(1.dp, WeatherYouExpressiveTokens.cardBorderColor()),
        modifier = modifier,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(3.dp)
                .drawBehind {
                    val stride = 40.dp.toPx()
                    val expandPx = pressExpand.toPx()
                    val from = minOf(thumbLead.value, thumbTrail.value)
                    val stretch = abs(thumbLead.value - thumbTrail.value)
                    val startShift = pressGroup.edgeShift(from, lensCount, expandPx)
                    val endShift = pressGroup.edgeShift(from + stretch + 1f, lensCount, expandPx)
                    val start = from * stride + startShift
                    val width = 38.dp.toPx() + stretch * stride + endShift - startShift
                    drawRoundRect(
                        color = thumbColor.value,
                        topLeft = Offset(
                            if (layoutDirection == LayoutDirection.Rtl) size.width - start - width else start,
                            0f,
                        ),
                        size = Size(width, size.height),
                        cornerRadius = CornerRadius(size.height / 2f),
                    )
                },
        ) {
            listOf(
                Triple(ExpressiveForecastLens.Conditions, Icons.Rounded.WbSunny, stringResource(DomainR.string.conditions)),
                Triple(ExpressiveForecastLens.Precipitation, Icons.Rounded.WaterDrop, stringResource(DomainR.string.precipitation)),
                Triple(ExpressiveForecastLens.Wind, Icons.Rounded.Air, stringResource(DomainR.string.wind)),
            ).forEach { (lens, icon, desc) ->
                val isSelected = selected == lens
                val lensInteractionSource = remember { MutableInteractionSource() }
                val isLensFocused by lensInteractionSource.collectIsFocusedAsState()
                pressGroup.TrackPress(lens.ordinal, lensInteractionSource)
                val tint by animateColorAsState(
                    targetValue = when {
                        isSelected && lens == ExpressiveForecastLens.Conditions && !isSkyActive -> onPrimaryColor
                        isSelected -> Color(0xFF0E1726)
                        else -> primaryColor.copy(alpha = 0.72f)
                    },
                    animationSpec = tween(220),
                    label = "lensTint_${lens.name}",
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.08f else 0.94f,
                    animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
                    label = "lensScale_${lens.name}",
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .expressivePressWidth(
                            state = pressGroup,
                            index = lens.ordinal,
                            count = lensCount,
                            expand = pressExpand,
                            baseWidth = 38.dp,
                        )
                        .height(34.dp)
                        .clip(CircleShape)
                        .then(
                            if (isLensFocused) {
                                Modifier.border(
                                    2.dp,
                                    // The thumb behind a selected lens can have the accent colour
                                    if (isSelected) tint else accentColor.copy(alpha = 0.92f),
                                    CircleShape,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .semantics {
                            role = Role.Tab
                            this.selected = isSelected
                        }
                        .clickable(
                            interactionSource = lensInteractionSource,
                            indication = if (isLensFocused) null else ripple(color = primaryColor),
                        ) {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(lens)
                            }
                        },
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = desc,
                        tint = tint,
                        modifier = Modifier
                            .size(17.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            },
                    )
                }
            }
        }
    }
}

/**
 * Material 3 Expressive 10-Day Forecast card — positioned immediately after Hourly Forecast.
 * Synchronizes with [ExpressiveForecastLens] to morph between Thermal Range Bars,
 * Precipitation Mini-Histograms (`mm` + `%`), and Wind Sparklines (`min–max`).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveTenDayForecastCard(
    futureDaysList: List<WeatherDay>,
    minWeekTemperature: Double,
    maxWeekTemperature: Double,
    onDayClick: (WeatherDay) -> Unit,
    modifier: Modifier = Modifier,
    alwaysStaticIcons: Boolean = false,
    lens: ExpressiveForecastLens = ExpressiveForecastLens.Conditions,
) {
    if (futureDaysList.isEmpty()) return
    val primaryColor = WeatherYouExpressiveTokens.primaryContentColor()
    val mutedColor = WeatherYouExpressiveTokens.mutedContentColor()
    val accentColor = WeatherYouExpressiveTokens.accentColor()
    val highlightColor = WeatherYouExpressiveTokens.cardHighlightColor()
    val trackColor = WeatherYouExpressiveTokens.trackColor()
    val rainColor = WeatherYouExpressiveTokens.rainColor()
    val isLightSurface = WeatherYouExpressiveTokens.isLightSurface()
    val weekSpan = (maxWeekTemperature - minWeekTemperature).takeIf { it > 0.1 } ?: 1.0
    val maxWeekWind = remember(futureDaysList) {
        futureDaysList.maxOfOrNull { maxOf(it.windSpeedMax, it.windSpeed) }?.coerceAtLeast(20.0) ?: 35.0
    }

    ExpressiveWeatherCard(
        modifier = modifier,
    ) {
        ExpressiveSectionHeader(
            title = stringResource(DomainR.string.next_x_days_forecast, futureDaysList.size),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = WeatherYouExpressiveTokens.headerIconColor(),
                    modifier = Modifier.size(15.dp),
                )
            },
            trailingAction = {
                AnimatedContent(
                    targetState = lens,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                    label = "tenDayTrailing",
                ) { activeLens ->
                    val label = when (activeLens) {
                        ExpressiveForecastLens.Conditions -> stringResource(DomainR.string.min_max)
                        ExpressiveForecastLens.Precipitation -> stringResource(DomainR.string.rain_chance)
                        ExpressiveForecastLens.Wind -> stringResource(DomainR.string.wind_range)
                    }
                    Text(
                        text = label,
                        color = mutedColor,
                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 12.sp),
                    )
                }
            },
        )

        Spacer(Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            futureDaysList.forEachIndexed { index, day ->
                val rowInteractionSource = remember { MutableInteractionSource() }
                val isRowFocused by rowInteractionSource.collectIsFocusedAsState()
                val rowShape = RoundedCornerShape(16.dp)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .outdent(
                            start = WeatherYouSpacing.HighlightHorizontal,
                            end = WeatherYouSpacing.HighlightHorizontal,
                        )
                        .rememberedWhenFocused()
                        .clip(rowShape)
                        .then(
                            if (isRowFocused) {
                                Modifier
                                    .background(highlightColor.softened())
                                    .border(2.dp, accentColor.copy(alpha = 0.92f), rowShape)
                            } else {
                                Modifier
                            },
                        )
                        .clickable(
                            interactionSource = rowInteractionSource,
                            indication = if (isRowFocused) null else LocalIndication.current,
                        ) { onDayClick(day) }
                        .padding(
                            horizontal = WeatherYouSpacing.HighlightHorizontal,
                            vertical = WeatherYouSpacing.HighlightVertical,
                        ),
                ) {
                    Text(
                        text = if (index == 0) {
                            stringResource(DomainR.string.today)
                        } else {
                            day.dateTime.getDayString()
                        },
                        color = primaryColor,
                        fontSize = 15.sp,
                        fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.width(56.dp),
                        maxLines = 1,
                    )

                    AnimatedContent(
                        targetState = lens,
                        transitionSpec = {
                            val wave = index * 24
                            (
                                fadeIn(tween(220, delayMillis = wave)) +
                                    slideInHorizontally(
                                        tween(360, delayMillis = wave, easing = ExpressiveOvershootEasing),
                                    ) { it / 12 }
                                ) togetherWith fadeOut(tween(140))
                        },
                        modifier = Modifier.weight(1f),
                        label = "tenDayRowLens_$index",
                    ) { activeLens ->
                        when (activeLens) {
                            ExpressiveForecastLens.Conditions -> {
                                val startFraction = ((day.minTemperature - minWeekTemperature) / weekSpan)
                                    .toFloat().coerceIn(0f, 0.85f)
                                val endFraction = ((day.maxTemperature - minWeekTemperature) / weekSpan)
                                    .toFloat().coerceIn(startFraction + 0.12f, 1f)
                                var rowAnimated by remember(futureDaysList, activeLens) { mutableStateOf(false) }
                                LaunchedEffect(futureDaysList, activeLens) {
                                    delay(index * 35L)
                                    rowAnimated = true
                                }
                                val animatedWidth by animateFloatAsState(
                                    targetValue = if (rowAnimated) (endFraction - startFraction) else 0.08f,
                                    animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
                                    label = "dayBar_$index",
                                )
                                val barGradient = listOf(day.minTemperature, day.maxTemperature).toGradientList()

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    WeatherIcon(
                                        weatherCondition = day.weatherCondition,
                                        isDaylight = true,
                                        alwaysStatic = alwaysStaticIcons,
                                        modifier = Modifier.size(30.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = day.minTemperature.temperatureString(),
                                        color = mutedColor,
                                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 14.sp),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(34.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(trackColor),
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            if (startFraction > 0.01f) {
                                                Spacer(Modifier.weight(startFraction))
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(animatedWidth.coerceAtLeast(0.05f))
                                                    .height(6.dp)
                                                    .clip(CircleShape)
                                                    .background(Brush.horizontalGradient(barGradient)),
                                            )
                                            val remaining = (1f - startFraction - animatedWidth).coerceAtLeast(0f)
                                            if (remaining > 0.01f) {
                                                Spacer(Modifier.weight(remaining))
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = day.maxTemperature.temperatureString(),
                                        color = primaryColor,
                                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(34.dp),
                                    )
                                }
                            }

                            ExpressiveForecastLens.Precipitation -> {
                                // 8-bar daily rain intensity histogram + mm + rain %
                                val buckets = remember(day) {
                                    if (day.hours.isNotEmpty()) {
                                        val chunk = (day.hours.size / 8).coerceAtLeast(1)
                                        List(8) { b ->
                                            val slice = day.hours.drop(b * chunk).take(chunk)
                                            val p = slice.maxOfOrNull { it.precipitationProbability } ?: 0.0
                                            (p / 100.0).toFloat().coerceIn(0f, 1f)
                                        }
                                    } else {
                                        val base = (day.precipitationProbability / 100.0).toFloat().coerceIn(0f, 1f)
                                        listOf(0.55f, 0.72f, 0.90f, 1.0f, 0.92f, 0.76f, 0.62f, 0.48f).map { base * it }
                                    }
                                }
                                val pillShape = RoundedCornerShape(4.dp)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        verticalAlignment = Alignment.Bottom,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(22.dp)
                                            .padding(end = 10.dp),
                                    ) {
                                        buckets.forEach { frac ->
                                            Box(
                                                contentAlignment = Alignment.BottomCenter,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight(),
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.BottomCenter,
                                                    modifier = Modifier
                                                        .width(6.dp)
                                                        .fillMaxHeight()
                                                        .clip(pillShape)
                                                        .background(trackColor.copy(alpha = trackColor.alpha * 0.40f)),
                                                ) {
                                                    if (frac > 0.04f) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .fillMaxHeight(frac.coerceAtLeast(0.16f))
                                                                .clip(pillShape)
                                                                .background(rainColor),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        text = day.precipitationAmount.precipitationString(day.precipitationType),
                                        color = mutedColor,
                                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(fontSize = 13.sp),
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                        modifier = Modifier.width(50.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.WaterDrop,
                                        contentDescription = null,
                                        tint = if (day.precipitationProbability >= 20.0) {
                                            rainColor
                                        } else {
                                            mutedColor.copy(alpha = 0.5f)
                                        },
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = day.precipitationProbability.percentageString(),
                                        color = if (day.precipitationProbability >= 20.0) {
                                            primaryColor
                                        } else {
                                            mutedColor
                                        },
                                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(34.dp),
                                    )
                                }
                            }

                            ExpressiveForecastLens.Wind -> {
                                // Daily wind sparkline curve + min–max speed range
                                val windSeries = remember(day) {
                                    if (day.hours.size >= 4) {
                                        val step = (day.hours.size / 8).coerceAtLeast(1)
                                        day.hours.filterIndexed { i, _ -> i % step == 0 }.map { it.windSpeed.toFloat() }
                                    } else {
                                        val lo = day.windSpeed.toFloat()
                                        val hi = maxOf(day.windSpeedMax, day.windSpeed * 1.35).toFloat()
                                        listOf(lo, (lo + hi) * 0.45f, hi * 0.9f, hi, hi * 0.85f, (lo + hi) * 0.5f, lo)
                                    }
                                }
                                val windUnit = WeatherYouAppState.appSettings.windUnitPreference
                                val minWindRaw = (windSeries.minOrNull() ?: day.windSpeed.toFloat()).toDouble()
                                val maxWindRaw = maxOf(
                                    (windSeries.maxOrNull() ?: day.windSpeedMax.toFloat()).toDouble(),
                                    minWindRaw + 2.0,
                                )
                                val peakColor = windSpeedColor(maxWindRaw, isLightSurface)
                                val minWindText = minWindRaw.convertSpeed(windUnit)
                                val maxWindText = maxWindRaw.speedString(windUnit)

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(22.dp)
                                            .padding(end = 12.dp),
                                    ) {
                                        val pts = windSeries.mapIndexed { i, v ->
                                            val x = (i.toFloat() / (windSeries.size - 1).coerceAtLeast(1)) * size.width
                                            val norm = (v / maxWeekWind.toFloat()).coerceIn(0.08f, 1f)
                                            val y = size.height - 2.dp.toPx() - norm * (size.height - 4.dp.toPx())
                                            Offset(x, y)
                                        }
                                        val line = Path().apply {
                                            moveTo(pts.first().x, pts.first().y)
                                            for (i in 1 until pts.size) {
                                                val prev = pts[i - 1]
                                                val curr = pts[i]
                                                val mx = (prev.x + curr.x) / 2f
                                                cubicTo(mx, prev.y, mx, curr.y, curr.x, curr.y)
                                            }
                                        }
                                        val area = Path().apply {
                                            addPath(line)
                                            lineTo(pts.last().x, size.height)
                                            lineTo(pts.first().x, size.height)
                                            close()
                                        }
                                        drawPath(
                                            path = area,
                                            brush = Brush.verticalGradient(
                                                colors = listOf(peakColor.copy(alpha = 0.34f), Color.Transparent),
                                            ),
                                        )
                                        drawPath(
                                            path = line,
                                            color = peakColor,
                                            style = Stroke(
                                                width = 2.2.dp.toPx(),
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round,
                                            ),
                                        )
                                    }

                                    Text(
                                        text = "$minWindText–$maxWindText",
                                        color = primaryColor,
                                        style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Lighter, also when the color is glass already. A plain copy(alpha) would make glass more solid. */
private fun Color.softened(): Color = copy(alpha = alpha * 0.55f)

/** Focus ring inside a solid pill. On its edge the ring would blend into a pale card. */
private fun Modifier.insetFocusRing(color: Color) = drawWithContent {
    drawContent()
    val inset = 4.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2f, size.height - inset * 2f),
        cornerRadius = CornerRadius(20.dp.toPx()),
        style = Stroke(width = 2.dp.toPx()),
    )
}

private fun windSpeedColor(speed: Double, onLight: Boolean): Color = when {
    speed >= 40.0 -> if (onLight) Color(0xFFB93A0A) else Color(0xFFFB923C)
    speed >= 24.0 -> if (onLight) Color(0xFF8A5A00) else Color(0xFFFACC15)
    speed >= 12.0 -> if (onLight) Color(0xFF0B6B78) else Color(0xFF2DD4BF)
    else -> if (onLight) Color(0xFF04724F) else Color(0xFF34D399)
}

/** Apple Weather sends the next hour as an English code. */
@StringRes
private fun nextHourConditionLabel(condition: String?): Int = when (condition?.lowercase(Locale.ROOT)) {
    null, "" -> DomainR.string.next_hour_now
    "clear" -> DomainR.string.condition_clear
    "rain" -> DomainR.string.condition_rain
    "snow" -> DomainR.string.condition_snow
    "hail" -> DomainR.string.condition_hail
    else -> DomainR.string.precipitation
}
