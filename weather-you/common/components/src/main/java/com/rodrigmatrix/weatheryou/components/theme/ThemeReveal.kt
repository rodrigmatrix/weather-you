package com.rodrigmatrix.weatheryou.components.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.rodrigmatrix.weatheryou.components.expressive.isExpressiveMotionEnabled
import kotlin.math.hypot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val REVEAL_MILLIS = 680
private const val MAX_WAIT_MILLIS = 1_000L
private val EdgeWidth = 28.dp

/** Where an option is on the screen, so its colors can spread from there. */
@Stable
class RevealSpot {
    internal var coordinates: LayoutCoordinates? = null
}

fun Modifier.revealSpot(spot: RevealSpot): Modifier = onPlaced { spot.coordinates = it }

/**
 * Lets new colors spread over the screen as a growing circle, like the sky does. A picture of the old
 * colors stays on top and the circle opens it. The theme itself must change at once, without fading.
 */
@Stable
class ThemeRevealState internal constructor(
    private val scope: CoroutineScope,
    internal val layer: GraphicsLayer,
    private val shownTheme: State<Any>,
) {
    internal var oldScreen by mutableStateOf<ImageBitmap?>(null)
        private set
    internal val progress = Animatable(0f)
    internal var center = Offset.Zero
        private set
    internal var container: LayoutCoordinates? = null
    private var job: Job? = null

    /** Runs [change] and shows its result from [spot] outwards once the shown theme is [newTheme]. */
    fun play(newTheme: Any, spot: RevealSpot, change: () -> Unit) {
        job?.cancel()
        job = scope.launch {
            val screen = container?.takeIf { it.isAttached }
            if (newTheme == shownTheme.value || screen == null || !isExpressiveMotionEnabled()) {
                oldScreen = null
                change()
                return@launch
            }
            val picture = layer.toImageBitmap()
            center = spot.coordinates?.takeIf { it.isAttached }
                ?.let { screen.localPositionOf(it, it.size.toSize().center) }
                ?: screen.size.toSize().center
            progress.snapTo(0f)
            oldScreen = picture
            change()
            withTimeoutOrNull(MAX_WAIT_MILLIS) { snapshotFlow { shownTheme.value }.first { it == newTheme } }
            // The new colors are drawn under the picture before it opens.
            withFrameNanos { }
            progress.animateTo(1f, tween(REVEAL_MILLIS, easing = FastOutSlowInEasing))
            oldScreen = null
        }
    }
}

/** [theme] is anything that changes together with the colors on screen. */
@Composable
fun rememberThemeRevealState(theme: Any): ThemeRevealState {
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    val shownTheme = rememberUpdatedState(theme)
    return remember(scope, layer) { ThemeRevealState(scope, layer, shownTheme) }
}

/** Goes on the whole screen, before its background. [edge] is the glow that runs ahead of the new colors. */
fun Modifier.themeReveal(state: ThemeRevealState, edge: Color): Modifier = this
    .onPlaced { state.container = it }
    .drawWithContent {
        // Includes the old picture drawn below, so a choice made halfway starts from what is on screen.
        state.layer.record { this@drawWithContent.drawContent() }
        drawLayer(state.layer)
    }
    // On its own: inside the recording above, this scope cannot turn dp into pixels.
    .drawWithContent {
        drawContent()
        drawOldScreen(state, edge)
    }

private fun DrawScope.drawOldScreen(state: ThemeRevealState, edge: Color) {
    val picture = state.oldScreen ?: return
    val progress = state.progress.value
    val center = state.center
    val radius = farthestCorner(center, size) * progress
    val circle = Path().apply { addOval(Rect(center, radius)) }
    clipPath(circle, ClipOp.Difference) { drawImage(picture) }
    if (progress > 0f) {
        val width = EdgeWidth.toPx()
        drawCircle(
            color = edge.copy(alpha = 0.5f * (1f - progress)),
            radius = radius + width / 2,
            center = center,
            style = Stroke(width),
        )
    }
}

internal fun farthestCorner(center: Offset, size: Size): Float = with(size.toRect()) {
    listOf(topLeft, topRight, bottomLeft, bottomRight).maxOf { hypot(it.x - center.x, it.y - center.y) }
}
