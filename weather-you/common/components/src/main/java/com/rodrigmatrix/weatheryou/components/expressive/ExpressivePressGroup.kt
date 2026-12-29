package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** A quick tap still plays this much of the press before it springs back. */
private const val MinimumTapPress = 0.75f

/**
 * Material 3 Expressive button-group motion for our own selectors: the pressed item grows and its
 * neighbours give up the same space, so the group keeps its overall size.
 */
@Stable
class ExpressivePressGroupState {
    private val presses = mutableStateMapOf<Any, Animatable<Float, AnimationVector1D>>()

    /** 0 at rest, 1 fully pressed. The spring can overshoot both ends. */
    fun press(key: Any?): Float = key?.let { presses[it]?.value } ?: 0f

    /** How far the leading edge of item [index] moves; the group's outer edges stay put. */
    fun edgeShift(index: Int, count: Int, expand: Float): Float =
        if (index in 1 until count) expand * (give(index - 1, count) - give(index, count)) else 0f

    /** [edgeShift] between two items, for thumbs that slide from one to the next. */
    fun edgeShift(position: Float, count: Int, expand: Float): Float {
        val index = floor(position).toInt()
        val start = edgeShift(index, count, expand)
        return start + (edgeShift(index + 1, count, expand) - start) * (position - index)
    }

    fun widthDelta(index: Int, count: Int, expand: Float): Float =
        edgeShift(index + 1, count, expand) - edgeShift(index, count, expand)

    /** Space each neighbour of [index] gives up, as a share of the full expansion. */
    private fun give(index: Int, count: Int): Float {
        val neighbours = (if (index > 0) 1 else 0) + (if (index < count - 1) 1 else 0)
        return if (neighbours == 0) 0f else press(index) / neighbours
    }

    @Composable
    fun TrackPress(key: Any, interactionSource: InteractionSource) {
        val pressSpec = WeatherYouExpressiveTokens.fastSpatialSpec<Float>()
        LaunchedEffect(this, key, interactionSource) {
            val animation = Animatable(0f)
            presses[key] = animation
            try {
                interactionSource.interactions.collectLatest { interaction ->
                    when (interaction) {
                        is PressInteraction.Press -> this@LaunchedEffect.launch {
                            animation.animateTo(1f, pressSpec)
                        }

                        is PressInteraction.Release -> {
                            snapshotFlow { animation.value }.first { it >= MinimumTapPress }
                            this@LaunchedEffect.launch { animation.animateTo(0f, pressSpec) }
                        }

                        is PressInteraction.Cancel -> this@LaunchedEffect.launch {
                            animation.animateTo(0f, pressSpec)
                        }
                    }
                }
            } finally {
                if (presses[key] === animation) presses.remove(key)
            }
        }
    }
}

@Composable
fun rememberExpressivePressGroupState(): ExpressivePressGroupState =
    remember { ExpressivePressGroupState() }

/**
 * Sizes item [index] of a horizontal group to [baseWidth] (or its natural width) plus its share of
 * the press motion. Read during layout only, so pressing never recomposes.
 */
fun Modifier.expressivePressWidth(
    state: ExpressivePressGroupState,
    index: Int,
    count: Int,
    expand: Dp,
    baseWidth: Dp? = null,
): Modifier = layout { measurable, constraints ->
    val base = baseWidth?.roundToPx() ?: measurable.maxIntrinsicWidth(constraints.maxHeight)
    val width = (base + state.widthDelta(index, count, expand.toPx()).roundToInt()).coerceAtLeast(0)
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(width, placeable.height) { placeable.place(0, 0) }
}

/** Grows while pressed and holds that size, for a control that stands alone. */
@Composable
fun Modifier.expressivePressGrow(interactionSource: InteractionSource, grow: Float): Modifier {
    val state = rememberExpressivePressGroupState()
    state.TrackPress(Unit, interactionSource)
    return expressivePressGrow(state, Unit, emptyList(), grow)
}

/**
 * Grows item [key] of a list or grid while it is pressed. The items in [neighbours] shrink a little
 * to make room. Read while drawing only, so pressing never recomposes.
 */
fun Modifier.expressivePressGrow(
    state: ExpressivePressGroupState,
    key: Any,
    neighbours: List<Any>,
    grow: Float,
): Modifier = graphicsLayer {
    var pressedNeighbours = 0f
    neighbours.forEach { pressedNeighbours += state.press(it) }
    val scale = 1f + grow * (state.press(key) - pressedNeighbours / 2)
    scaleX = scale
    scaleY = scale
}

/** Where a card sits in a row of cards that share press motion. */
@Stable
class ExpressivePressSlot(
    val state: ExpressivePressGroupState,
    val key: Any,
    private val startKey: Any?,
    private val endKey: Any?,
) {
    private val hasNeighbour = startKey != null || endKey != null

    fun startGrowth(expand: Float): Float = growth(startKey, expand)

    fun endGrowth(expand: Float): Float = growth(endKey, expand)

    private fun growth(neighbour: Any?, expand: Float): Float =
        if (neighbour == null) 0f else expand * (state.press(key) - state.press(neighbour))

    /** With nobody beside it, a card grows in place instead. */
    fun growsInPlace(): Boolean = !hasNeighbour
}

val LocalExpressivePressSlot = staticCompositionLocalOf<ExpressivePressSlot?> { null }

internal val ExpressiveCardPressExpand = 8.dp

/** Stretches a card past its grid cell towards its neighbour without changing the cell. */
internal fun Modifier.expressivePressCard(slot: ExpressivePressSlot?): Modifier =
    if (slot == null) this else layout { measurable, constraints ->
        val expand = ExpressiveCardPressExpand.toPx()
        val start = slot.startGrowth(expand).roundToInt()
        val end = slot.endGrowth(expand).roundToInt()
        val width = constraints.maxWidth
        val placeable = measurable.measure(
            constraints.copy(minWidth = width + start + end, maxWidth = width + start + end),
        )
        layout(width, placeable.height) { placeable.placeRelative(-start, 0) }
    }

/** Keeps the content at its resting width, so text never rewraps while the card stretches. */
internal fun Modifier.expressivePressCardContent(slot: ExpressivePressSlot?): Modifier =
    if (slot == null) this else layout { measurable, constraints ->
        val expand = ExpressiveCardPressExpand.toPx()
        val delta = slot.startGrowth(expand).roundToInt() + slot.endGrowth(expand).roundToInt()
        val restingWidth = (constraints.maxWidth - delta).coerceAtLeast(0)
        val placeable = measurable.measure(
            Constraints(restingWidth, restingWidth, constraints.minHeight, constraints.maxHeight),
        )
        layout(constraints.maxWidth, placeable.height) { placeable.place(delta / 2, 0) }
    }