package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouSpacing
import kotlin.math.PI
import kotlin.math.sin

/**
 * Ambient rain state for iOS-Weather-style water droplet accumulation & rim splashes
 * on [ExpressiveWeatherCard] glass surfaces.
 */
val LocalIsRaining = compositionLocalOf { false }

/**
 * Reusable Material 3 Expressive surface container that grows while pressed, with corner-radius
 * morphing (28.dp -> 18.dp). In a row with a [LocalExpressivePressSlot] it widens into its neighbour. Designed for reuse across Phone, Tablet, and TV.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveWeatherCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = WeatherYouExpressiveTokens.cardContainerColor(),
    borderColor: Color = WeatherYouExpressiveTokens.cardBorderColor(),
    restingCornerRadius: Dp = 28.dp,
    pressedCornerRadius: Dp = 18.dp,
    contentPaddingHorizontal: Dp = WeatherYouSpacing.CardHorizontal,
    contentPaddingVertical: Dp = WeatherYouSpacing.CardVertical,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val pressSlot = LocalExpressivePressSlot.current
    pressSlot?.state?.TrackPress(pressSlot.key, interactionSource)

    val targetScale = when {
        onClick == null -> 1f
        isPressed && isFocused -> 1.045f
        isPressed && pressSlot?.growsInPlace() != false -> 1.02f
        isFocused -> 1.028f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "expressiveCardScale",
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed && onClick != null) pressedCornerRadius else restingCornerRadius,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "expressiveCardCorner",
    )

    val shape = RoundedCornerShape(cornerRadius)
    val focusBorderColor = WeatherYouExpressiveTokens.accentColor().copy(alpha = 0.92f)
    val border = if (isFocused && onClick != null) {
        BorderStroke(2.dp, focusBorderColor)
    } else {
        BorderStroke(1.dp, borderColor)
    }
    val resolvedContainerColor = if (isFocused && onClick != null) {
        lerp(containerColor, Color.White, 0.10f)
    } else {
        containerColor
    }
    val isRaining = LocalIsRaining.current

    if (onClick != null) {
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = shape,
            color = resolvedContainerColor,
            border = border,
            modifier = modifier
                .fillMaxWidth()
                .scale(scale)
                .expressivePressCard(pressSlot),
        ) {
            Box {
                Column(
                    modifier = Modifier
                        .expressivePressCardContent(pressSlot)
                        .padding(
                            horizontal = contentPaddingHorizontal,
                            vertical = contentPaddingVertical,
                        ),
                    content = content,
                )
                if (isRaining) {
                    ExpressiveCardRainDropletsOverlay(
                        modifier = Modifier.matchParentSize(),
                    )
                }
            }
        }
    } else {
        Surface(
            shape = shape,
            color = containerColor,
            border = border,
            modifier = modifier.fillMaxWidth(),
        ) {
            Box {
                Column(
                    modifier = Modifier.padding(
                        horizontal = contentPaddingHorizontal,
                        vertical = contentPaddingVertical,
                    ),
                    content = content,
                )
                if (isRaining) {
                    ExpressiveCardRainDropletsOverlay(
                        modifier = Modifier.matchParentSize(),
                    )
                }
            }
        }
    }
}

/**
 * iOS-Weather-style rain droplets accumulating along the top glass rim of cards,
 * with micro splash arcs where raindrops strike the top edge and droplets gently sliding down.
 * Drawn strictly on GPU Canvas to avoid recomposition.
 */
@Composable
private fun ExpressiveCardRainDropletsOverlay(
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cardRainDroplets")
    val splashCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rimSplashCycle",
    )
    val slideCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "dropletSlideCycle",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val rimY = 2.5.dp.toPx()

        // Subtle wet sheen along top rim
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0x55D8F2FF),
                    Color(0x88FFFFFF),
                    Color(0x55D8F2FF),
                    Color.Transparent,
                ),
            ),
            start = Offset(w * 0.08f, 1.dp.toPx()),
            end = Offset(w * 0.92f, 1.dp.toPx()),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Clinging water beads accumulated along the top rim
        val beadPositions = floatArrayOf(0.11f, 0.19f, 0.27f, 0.36f, 0.44f, 0.55f, 0.63f, 0.72f, 0.81f, 0.89f)
        beadPositions.forEachIndexed { idx, xFrac ->
            val bx = w * xFrac
            val grow = 0.72f + 0.28f * ((sin(slideCycle * 2f * PI.toFloat() + idx * 1.1f) + 1f) * 0.5f)
            val rx = (2.2f + (idx % 3) * 0.9f).dp.toPx() * grow
            val ry = (1.6f + (idx % 2) * 0.7f).dp.toPx() * grow

            // Translucent water bead body
            drawOval(
                color = Color(0x66BFE8FF),
                topLeft = Offset(bx - rx, rimY - ry * 0.4f),
                size = Size(rx * 2f, ry * 2f),
            )
            // Specular highlight glint on top-left of droplet
            drawCircle(
                color = Color(0xCCFFFFFF),
                radius = (rx * 0.28f).coerceAtLeast(1f),
                center = Offset(bx - rx * 0.32f, rimY + ry * 0.15f),
            )
        }

        // Micro splash crown ripples where falling raindrops hit the card top edge
        val splashAnchors = floatArrayOf(0.16f, 0.39f, 0.64f, 0.84f)
        splashAnchors.forEachIndexed { idx, xFrac ->
            val localT = (splashCycle + idx * 0.27f) % 1f
            if (localT < 0.26f) {
                val p = localT / 0.26f
                val fade = (1f - p) * 0.75f
                val sx = w * xFrac
                val spread = (3f + p * 10f).dp.toPx()
                val bounceY = (1f - (2f * p - 1f) * (2f * p - 1f)) * 5.dp.toPx()
                drawCircle(
                    color = Color(0xFFD8F3FF).copy(alpha = fade),
                    radius = (1.4f * (1f - p * 0.4f)).dp.toPx(),
                    center = Offset(sx - spread * 0.6f, rimY + bounceY * 0.4f),
                )
                drawCircle(
                    color = Color(0xFFD8F3FF).copy(alpha = fade),
                    radius = (1.3f * (1f - p * 0.4f)).dp.toPx(),
                    center = Offset(sx + spread * 0.6f, rimY + bounceY * 0.5f),
                )
                drawArc(
                    color = Color.White.copy(alpha = fade * 0.65f),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(sx - spread * 0.5f, rimY - 1.dp.toPx()),
                    size = Size(spread, (3.5f + p * 3f).dp.toPx()),
                    style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }

        // 3 slow droplets detaching from the top rim and sliding slightly down the glass
        val sliders = floatArrayOf(0.24f, 0.58f, 0.79f)
        sliders.forEachIndexed { idx, xFrac ->
            val t = (slideCycle + idx * 0.33f) % 1f
            if (t > 0.35f) {
                val slideP = (t - 0.35f) / 0.65f
                val dx = w * xFrac + sin(slideP * PI.toFloat() * 2f + idx) * 2.dp.toPx()
                val dy = rimY + slideP * slideP * (h * 0.42f)
                val alpha = (1f - slideP) * 0.55f
                val r = (1.8f + (idx % 2) * 0.6f).dp.toPx()
                drawOval(
                    color = Color(0xFFC8ECFF).copy(alpha = alpha),
                    topLeft = Offset(dx - r, dy - r * 1.25f),
                    size = Size(r * 2f, r * 2.5f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha * 1.3f),
                    radius = r * 0.32f,
                    center = Offset(dx - r * 0.25f, dy - r * 0.35f),
                )
            }
        }
    }
}

@Composable
fun ExpressiveSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    contentColor: Color = WeatherYouExpressiveTokens.primaryContentColor(),
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(WeatherYouSpacing.HeaderIconGap))
        }
        Text(
            text = title,
            color = contentColor.copy(alpha = 0.88f),
            style = WeatherYouExpressiveTokens.SectionTitleStyle,
            modifier = Modifier.weight(1f),
        )
        if (trailingAction != null) {
            Spacer(Modifier.width(WeatherYouSpacing.Small))
            trailingAction()
        }
    }
}

/**
 * Staggered Material 3 Expressive spatial spring entrance wrapper.
 * See [expressiveSectionMotion] for the entrance, paging cascade and refresh ripple it applies.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveStaggeredEntrance(
    index: Int,
    animationKey: Any,
    modifier: Modifier = Modifier,
    entranceKey: Any = index,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.expressiveSectionMotion(index, animationKey, entranceKey),
    ) {
        content()
    }
}
