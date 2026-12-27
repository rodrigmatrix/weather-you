@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)

package com.rodrigmatrix.weatheryou.presentation.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateBounds
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.rectangle
import com.rodrigmatrix.weatheryou.R
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveForecastLens
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveHeroWeather
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveHourlyForecastCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWeatherSkyBackdrop
import com.rodrigmatrix.weatheryou.components.expressive.LocalIsRaining
import com.rodrigmatrix.weatheryou.components.expressive.expressiveSectionMotion
import com.rodrigmatrix.weatheryou.components.theme.LocalWeatherYouThemeSettingsEnabled
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import kotlin.math.hypot

/** What the picture at the top shows. It is one element that changes shape from step to step. */
internal enum class StageScene {
    Logo,

    /** The top of the app's own forecast screen. */
    Forecast,

    /** Only the hours, to leave room for the pickers. */
    Hours,
    Location,
    Notifications;

    val isIcon get() = this == Location || this == Notifications
}

private val IconStageSize = 200.dp
private val LogoSize = 184.dp
private const val STAGE_CORNER = 36

/** The cookie has nine equal sides, so a ninth of a turn repeats without a visible jump. */
private const val COOKIE_STEP = 40f
private const val SUNNY_TURN = 90f
private const val SKY_COVERS_TEXT = 0.75f

private val LogoBackground = Color(0xFFDFE5FF)
private val RainyConditions = setOf(WeatherCondition.Rain, WeatherCondition.Thunderstorm)

private val RectToCookie = Morph(
    RoundedPolygon.rectangle(
        width = 1f,
        height = 1f,
        rounding = CornerRounding(0.1f),
        centerX = 0.5f,
        centerY = 0.5f,
    ),
    MaterialShapes.Cookie9Sided,
)
private val CookieToSunny = Morph(MaterialShapes.Cookie9Sided, MaterialShapes.Sunny)
private val CircleToCookie = Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided)

@Composable
internal fun SharedTransitionScope.OnboardingStage(
    scene: StageScene,
    isSky: Boolean,
    isDone: Boolean,
    selectedHour: Int,
    onHourSelected: (Int) -> Unit,
    width: Dp,
    logoHeight: Dp,
    /** Changing it makes the stage bounce. */
    bounceKey: Any,
    modifier: Modifier = Modifier,
) {
    val colors = WeatherYouTheme.colorScheme
    val hour = OnboardingForecast.hours[selectedHour]
    val showsSky = scene == StageScene.Logo || (isSky && !scene.isIcon)

    val toCookie = animateFloatAsState(
        if (scene.isIcon) 1f else 0f,
        spring(dampingRatio = 0.8f, stiffness = 260f),
        label = "stageCookie",
    )
    val toSunny = animateFloatAsState(
        if (scene.isIcon && isDone) 1f else 0f,
        spring(dampingRatio = 0.6f, stiffness = 200f),
        label = "stageSunny",
    )
    val skyReveal = animateFloatAsState(
        if (showsSky) 1f else 0f,
        tween(680, easing = FastOutSlowInEasing),
        label = "skyReveal",
    )
    // The text changes color when the edge of the sky passes it, so it is never dark on a dark sky.
    val isOnSky by remember { derivedStateOf { skyReveal.value > SKY_COVERS_TEXT } }
    val turn = cookieTurn()
    val bounce = remember { Animatable(1f) }
    var bouncedFor by remember { mutableStateOf(bounceKey) }
    LaunchedEffect(bounceKey) {
        if (bouncedFor == bounceKey) return@LaunchedEffect
        bouncedFor = bounceKey
        bounce.animateTo(0.955f, spring(stiffness = 1800f))
        bounce.animateTo(1f, spring(dampingRatio = 0.34f, stiffness = 320f))
    }
    val base by animateColorAsState(
        when {
            scene.isIcon && isDone -> colors.primary
            scene.isIcon -> colors.primaryContainer
            else -> lerp(colors.background, colors.primaryContainer, 0.4f)
        },
        tween(450),
        label = "stageBase",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .animateBounds(
                lookaheadScope = this,
                boundsTransform = { _, _ -> spring(dampingRatio = 0.72f, stiffness = 260f) },
            )
            .then(if (scene.isIcon) Modifier.size(IconStageSize) else Modifier.width(width))
            .graphicsLayer {
                scaleX = bounce.value
                scaleY = bounce.value
                clip = true
                shape = StageShape(toCookie.value, toSunny.value, turn.value)
            }
            .background(base),
    ) {
        SkyLayer({ skyReveal.value }, hour.weatherCondition, hour.isDaylight, Modifier.matchParentSize())
        CompositionLocalProvider(
            LocalIsRaining provides (showsSky && hour.weatherCondition in RainyConditions),
            LocalWeatherYouThemeSettingsEnabled provides
                WeatherYouTheme.themeSettings.copy(showWeatherAnimations = isOnSky),
        ) {
            AnimatedContent(
                targetState = scene,
                contentKey = { if (it == StageScene.Hours) StageScene.Forecast else it },
                transitionSpec = {
                    (fadeIn(tween(380, delayMillis = 90)) + scaleIn(spring(0.55f, 300f), initialScale = 0.82f)) togetherWith
                        (fadeOut(tween(220)) + scaleOut(tween(320), targetScale = 1.25f)) using
                        SizeTransform(clip = false) { _, _ -> snap() }
                },
                contentAlignment = Alignment.Center,
                label = "stageScene",
            ) { shown ->
                when (shown) {
                    StageScene.Logo -> LogoScene(turn = { turn.value }, Modifier.requiredWidth(width).height(logoHeight))
                    StageScene.Forecast, StageScene.Hours -> ForecastScene(
                        showsCurrent = shown == StageScene.Forecast,
                        selectedHour = selectedHour,
                        onHourSelected = onHourSelected,
                        // Laid out at its final size, so it is uncovered instead of squeezed while the stage grows.
                        modifier = Modifier.requiredWidth(width).wrapContentHeight(Alignment.Top, unbounded = true),
                    )
                    StageScene.Location, StageScene.Notifications -> IconScene(shown, isDone)
                }
            }
        }
    }
}

@Composable
private fun cookieTurn() = rememberInfiniteTransition(label = "cookie").animateFloat(
    initialValue = 0f,
    targetValue = COOKIE_STEP,
    animationSpec = infiniteRepeatable(tween(4_500, easing = LinearEasing)),
    label = "cookieTurn",
)

/** The sky opens as a growing circle and closes the same way. */
@Composable
private fun SkyLayer(reveal: () -> Float, condition: WeatherCondition, isDaylight: Boolean, modifier: Modifier) {
    val isVisible by remember { derivedStateOf { reveal() > 0f } }
    if (!isVisible) return
    Crossfade(
        targetState = condition to isDaylight,
        animationSpec = tween(700),
        label = "sky",
        modifier = modifier.graphicsLayer {
            clip = true
            shape = CircleRevealShape(reveal())
            // The last bit fades, or it would linger under the hours.
            alpha = ((reveal() - 0.2f) * 3f).coerceIn(0f, 1f)
        },
    ) { (shownCondition, shownDaylight) ->
        ExpressiveWeatherSkyBackdrop(shownCondition, shownDaylight, Modifier.fillMaxSize())
    }
}

@Composable
private fun LogoScene(turn: () -> Float, modifier: Modifier) {
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.48f, stiffness = 170f)) }
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(LogoSize).graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
                rotationZ = (1f - pop.value) * -70f
            },
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        clip = true
                        shape = StageShape(toCookie = 1f, toSunny = 0f, turn = turn())
                    }
                    .background(LogoBackground),
            )
            Image(
                painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                // The launcher drawing keeps a wide empty margin.
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    scaleX = 1.45f
                    scaleY = 1.45f
                },
            )
        }
    }
}

@Composable
private fun ForecastScene(
    showsCurrent: Boolean,
    selectedHour: Int,
    onHourSelected: (Int) -> Unit,
    modifier: Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var lens by remember { mutableStateOf(ExpressiveForecastLens.Conditions) }
    val hours = OnboardingForecast.hours
    Column(modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
        AnimatedVisibility(
            visible = showsCurrent,
            enter = expandVertically(spring(0.75f, 280f)) + fadeIn(tween(300, delayMillis = 80)) + scaleIn(spring(0.6f, 300f), 0.85f),
            exit = shrinkVertically(spring(0.85f, 320f)) + fadeOut(tween(160)) + scaleOut(tween(260), 0.85f),
        ) {
            ExpressiveHeroWeather(
                weatherLocation = OnboardingForecast.location,
                selectedHour = hours[selectedHour].takeIf { selectedHour > 0 },
                showHeader = false,
                iconSize = 96.dp,
                modifier = Modifier
                    .expressiveSectionMotion(index = 1, animationKey = Unit)
                    .padding(start = 8.dp, end = 8.dp, bottom = 10.dp),
            )
        }
        ExpressiveHourlyForecastCard(
            hoursList = hours,
            selectedIndex = selectedHour,
            onHourSelected = {
                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onHourSelected(it)
            },
            // There is no chart to open here, so the title steps through the three views instead.
            onDetailsClick = { lens = lens.next() },
            lens = lens,
            onLensChange = { lens = it },
            modifier = Modifier.expressiveSectionMotion(index = 3, animationKey = Unit),
        )
    }
}

private fun ExpressiveForecastLens.next() =
    ExpressiveForecastLens.entries[(ordinal + 1) % ExpressiveForecastLens.entries.size]

@Composable
private fun IconScene(scene: StageScene, isDone: Boolean) {
    val colors = WeatherYouTheme.colorScheme
    Box(Modifier.size(IconStageSize), contentAlignment = Alignment.Center) {
        AnimatedContent(
            targetState = isDone,
            transitionSpec = {
                (fadeIn(tween(160)) + scaleIn(spring(0.42f, 340f), initialScale = 0.2f)) togetherWith
                    (fadeOut(tween(120)) + scaleOut(tween(180), targetScale = 0.4f)) using SizeTransform(clip = false)
            },
            label = "stageIcon",
        ) { done ->
            Icon(
                imageVector = when {
                    done -> Icons.Rounded.Check
                    scene == StageScene.Location -> Icons.Rounded.LocationOn
                    else -> Icons.Rounded.Notifications
                },
                contentDescription = null,
                tint = if (done) colors.onPrimary else colors.onPrimaryContainer,
                modifier = Modifier.size(84.dp),
            )
        }
    }
}

/** A rounded rectangle that turns into a cookie, and the cookie into a sun. Values may overshoot. */
private data class StageShape(val toCookie: Float, val toSunny: Float, val turn: Float) : Shape {

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        if (toCookie <= 0.001f) {
            val corner = with(density) { STAGE_CORNER.dp.toPx() }
            return Outline.Rounded(
                androidx.compose.ui.geometry.RoundRect(size.toRect(), androidx.compose.ui.geometry.CornerRadius(corner)),
            )
        }
        val sunny = toSunny.coerceIn(0f, 1f)
        val cookie = toCookie.coerceIn(0f, 1f)
        val path = if (sunny > 0f) CookieToSunny.toPath(sunny) else RectToCookie.toPath(cookie)
        return path.outline(size, degrees = cookie * turn * (1f - sunny) + toSunny * SUNNY_TURN)
    }
}

/** A color dot that becomes a cookie when it is picked. */
internal data class SwatchShape(val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
        CircleToCookie.toPath(progress.coerceIn(0f, 1f)).outline(size, degrees = progress * SUNNY_TURN)
}

private data class CircleRevealShape(val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        if (progress >= 1f) return Outline.Rectangle(size.toRect())
        val center = Offset(size.width / 2, size.height)
        val radius = hypot(size.width / 2, size.height) * progress
        return Outline.Generic(Path().apply { addOval(Rect(center, radius)) })
    }
}

/** Fits a path drawn from 0 to 1 into [size], turned around its middle. */
private fun Path.outline(size: Size, degrees: Float): Outline {
    val matrix = Matrix().apply {
        scale(size.width, size.height)
        translate(0.5f, 0.5f)
        rotateZ(degrees)
        translate(-0.5f, -0.5f)
    }
    transform(matrix)
    return Outline.Generic(this)
}
