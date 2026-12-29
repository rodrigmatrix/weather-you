package com.rodrigmatrix.weatheryou.components.theme

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset

/**
 * The spacing used by the expressive screens. Pick a role first, and a step of the scale only when
 * no role fits, so the same kind of gap is the same size everywhere.
 */
object WeatherYouSpacing {
    // Scale
    val XSmall = 4.dp
    val Small = 8.dp
    val Medium = 12.dp
    val Large = 16.dp
    val XLarge = 24.dp

    // Cards
    val CardHorizontal = Large
    val CardVertical = 14.dp

    /** Between two cards, in both directions. */
    val CardGap = Medium

    /** Between the icon and the title of a card. */
    val HeaderIconGap = Small

    /** Between the title of a card and what is below it. */
    val HeaderBottom = Medium

    // Highlight of a focusable part of a card, like a day or the title
    val HighlightHorizontal = Small
    val HighlightVertical = 6.dp

    // TV
    /** From the edge of a TV pane to its cards. */
    val TvPane = Large

    /** From the edge of a full TV page, like search or settings, to its content. */
    val TvPage = 28.dp

    /** Inside the cards of the narrow TV city list. */
    val TvRailCard = PaddingValues(horizontal = 14.dp, vertical = Medium)
}

/**
 * Lets an element reach past its slot without moving anything else. A focusable part of a card uses
 * it with the same amount of inner padding: the highlight gets room around the text, and the text
 * still lines up with the rest of the card.
 */
fun Modifier.outdent(
    start: Dp = 0.dp,
    end: Dp = 0.dp,
    vertical: Dp = 0.dp,
): Modifier = layout { measurable, constraints ->
    val startPx = start.roundToPx()
    val horizontalPx = startPx + end.roundToPx()
    val verticalPx = vertical.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontalPx, verticalPx * 2))
    val width = constraints.constrainWidth(placeable.width - horizontalPx)
    val height = constraints.constrainHeight(placeable.height - verticalPx * 2)
    layout(width, height) { placeable.placeRelative(-startPx, -verticalPx) }
}
