package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import kotlinx.coroutines.delay
import kotlin.coroutines.coroutineContext

/** Overshooting ease for staggered (delayed) tweens, where a spring cannot carry a start delay. */
val ExpressiveOvershootEasing: Easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

/** `false` when the user turned system animations off, so staggers and loops can be skipped. */
suspend fun isExpressiveMotionEnabled(): Boolean =
    coroutineContext[MotionDurationScale]?.scaleFactor != 0f

/**
 * Remembers which sections already played their entrance (lazy items lose their own state when
 * scrolled away), and broadcasts [settle] so visible sections ripple once new data has landed.
 */
@Stable
class ExpressiveEntranceRegistry {
    private val played = mutableSetOf<Any>()

    var settleTick by mutableIntStateOf(0)
        private set

    fun hasPlayed(key: Any) = key in played

    fun markPlayed(key: Any) {
        played += key
    }

    fun settle() {
        settleTick++
    }
}

val LocalExpressiveEntranceRegistry = staticCompositionLocalOf<ExpressiveEntranceRegistry?> { null }

/** Signed distance (in pages) of the hosting pager page from the viewport. Read in the draw phase only. */
val LocalPagerMotionOffset = staticCompositionLocalOf<() -> Float> { { 0f } }

/**
 * Expressive section motion, all in the draw phase:
 * - a one-shot spring entrance, staggered by [index];
 * - a finger-driven cascade while paging between cities (lower sections trail the hero);
 * - a short ripple when [ExpressiveEntranceRegistry.settle] fires after a refresh.
 */
@Composable
fun Modifier.expressiveSectionMotion(
    index: Int,
    animationKey: Any,
    entranceKey: Any = index,
    cascadeIndex: Int = index,
): Modifier {
    val registry = LocalExpressiveEntranceRegistry.current
    val pagerOffset = LocalPagerMotionOffset.current
    val spatialSpec = WeatherYouExpressiveTokens.defaultSpatialSpec<Float>()
    val progress = remember(animationKey, registry) {
        Animatable(if (registry?.hasPlayed(entranceKey) == true) 1f else 0f)
    }
    val ripple = remember { Animatable(0f) }

    LaunchedEffect(progress) {
        if (progress.value == 1f) return@LaunchedEffect
        registry?.markPlayed(entranceKey)
        if (isExpressiveMotionEnabled()) delay(index.coerceAtMost(8) * 55L)
        progress.animateTo(1f, animationSpec = spatialSpec)
    }

    val settleTick = registry?.settleTick ?: 0
    val initialTick = remember(registry) { settleTick }
    LaunchedEffect(settleTick) {
        if (settleTick == initialTick || !isExpressiveMotionEnabled()) return@LaunchedEffect
        delay(cascadeIndex.coerceAtMost(8) * 40L)
        ripple.animateTo(1f, animationSpec = spring(stiffness = 1600f))
        ripple.animateTo(0f, animationSpec = spring(dampingRatio = 0.45f, stiffness = 320f))
    }

    return graphicsLayer {
        val p = progress.value
        val r = ripple.value
        alpha = p.coerceIn(0f, 1f)
        translationY = (1f - p) * 28.dp.toPx() + r * 7.dp.toPx()
        translationX = -pagerOffset().coerceIn(-1f, 1f) * cascadeIndex.coerceAtMost(6) * 22.dp.toPx()
        val s = 0.94f + 0.06f * p - 0.025f * r
        scaleX = s
        scaleY = s
    }
}

private data class RollingDigit(val char: Char, val value: Int)

/** Odometer-style number: only digits that change roll, upwards when rising and downwards when falling. */
@Composable
fun ExpressiveRollingNumber(
    value: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    suffix: String = "°",
) {
    val label = "$value$suffix"
    val spatial = spring<androidx.compose.ui.unit.IntOffset>(dampingRatio = 0.62f, stiffness = 420f)
    // Digits read from left to right in every language, or 18 would show as 81 in Arabic.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier.clearAndSetSemantics { text = AnnotatedString(label) },
        ) {
            label.forEachIndexed { i, char ->
                // Keyed from the right so units stay units when 9 becomes 10
                key(label.length - i) {
                    AnimatedContent(
                        targetState = RollingDigit(char, value),
                        contentKey = { it.char },
                        transitionSpec = {
                            val direction = if (targetState.value >= initialState.value) 1 else -1
                            (
                                slideInVertically(spatial) { direction * it * 3 / 5 } +
                                    fadeIn(spring(stiffness = 900f)) +
                                    scaleIn(spring(dampingRatio = 0.6f, stiffness = 420f), initialScale = 0.7f)
                                ) togetherWith (
                                slideOutVertically(spatial) { -direction * it * 3 / 5 } +
                                    fadeOut(spring(stiffness = 1600f)) +
                                    scaleOut(targetScale = 0.7f)
                                ) using SizeTransform(clip = false)
                        },
                        label = "rollingDigit",
                    ) { digit ->
                        Text(text = digit.char.toString(), color = color, style = style, maxLines = 1)
                    }
                }
            }
        }
    }
}

/**
 * Value at horizontal [fraction] (0..1) of the smooth curve the weather charts draw through [values]
 * (`cubicTo(midX, prev.y, midX, curr.y, ...)`), so a marker can glide along the line itself.
 */
fun smoothCurveValueAt(values: List<Float>, fraction: Float): Float {
    if (values.isEmpty()) return 0f
    val position = fraction.coerceIn(0f, 1f) * values.lastIndex
    val from = position.toInt().coerceAtMost((values.lastIndex - 1).coerceAtLeast(0))
    val to = (from + 1).coerceAtMost(values.lastIndex)
    val x = position - from
    var low = 0f
    var high = 1f
    repeat(10) {
        val t = (low + high) / 2f
        val curveX = 1.5f * t * (1f - t) + t * t * t
        if (curveX < x) low = t else high = t
    }
    val t = (low + high) / 2f
    return values[from] + (values[to] - values[from]) * (t * t * (3f - 2f * t))
}
