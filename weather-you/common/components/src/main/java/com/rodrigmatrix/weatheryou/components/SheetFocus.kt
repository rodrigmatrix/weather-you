package com.rodrigmatrix.weatheryou.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import kotlinx.coroutines.launch

/**
 * Makes a full-screen sheet work with a remote or keyboard: it takes the focus when it opens, keeps it while
 * open, and Up and Down scroll what has nothing to focus. With [scrollFirst], for long texts, the page scrolls
 * to its end before the focus moves on.
 */
@Composable
fun Modifier.sheetFocus(isOpen: Boolean, scrollState: ScrollState, scrollFirst: Boolean = false): Modifier {
    val requester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val inputMode = LocalInputModeManager.current
    val scope = rememberCoroutineScope()
    val step = with(LocalDensity.current) { 220.dp.toPx() }
    LaunchedEffect(isOpen) {
        if (isOpen && inputMode.inputMode == InputMode.Keyboard) requester.requestFocus()
    }
    return this
        .focusRequester(requester)
        .focusProperties { onExit = { if (isOpen) cancelFocusChange() } }
        .onPreviewKeyEvent { event ->
            val direction = when (event.key) {
                Key.DirectionDown -> FocusDirection.Down
                Key.DirectionUp -> FocusDirection.Up
                else -> return@onPreviewKeyEvent false
            }
            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            val isDown = direction == FocusDirection.Down
            val canScroll = if (isDown) scrollState.canScrollForward else scrollState.canScrollBackward
            val hasMoved = !(scrollFirst && canScroll) && focusManager.moveFocus(direction)
            if (!hasMoved && canScroll) scope.launch { scrollState.animateScrollBy(if (isDown) step else -step) }
            true
        }
        .focusGroup()
}

/**
 * An outline just inside whatever has the focus, so a scrolling or rounded container can never cut
 * it. On a filled element pass its content [color]. Touch never shows it.
 */
@Composable
fun Modifier.focusRing(shape: Shape, color: Color = WeatherYouTheme.colorScheme.onSurface): Modifier {
    var isFocused by remember { mutableStateOf(false) }
    return this
        .onFocusChanged { isFocused = it.hasFocus }
        .drawWithContent {
            drawContent()
            if (isFocused) {
                val inset = 3.dp.toPx()
                val outline = shape.createOutline(Size(size.width - inset * 2, size.height - inset * 2), layoutDirection, this)
                translate(inset, inset) { drawOutline(outline, color, style = Stroke(2.dp.toPx())) }
            }
        }
}

/** The last card focused with a remote, so closing the sheet it opened can go back to it. */
class LastFocusedCard {
    internal var requester: FocusRequester? = null

    /** False when the card is gone, for example after a refresh. */
    fun requestFocus(): Boolean = runCatching { requester?.requestFocus() ?: false }.getOrDefault(false)
}

/** Null where nothing goes back to a card, like on the phone. */
val LocalLastFocusedCard = staticCompositionLocalOf<LastFocusedCard?> { null }

@Composable
fun Modifier.rememberedWhenFocused(): Modifier {
    val lastFocused = LocalLastFocusedCard.current ?: return this
    val requester = remember { FocusRequester() }
    return this
        .focusRequester(requester)
        .onFocusChanged { if (it.hasFocus) lastFocused.requester = requester }
}
