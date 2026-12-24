package com.rodrigmatrix.weatheryou.components.expressive

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import kotlinx.coroutines.delay

/**
 * Reusable Material 3 Expressive surface container with spatial spring press compression
 * and corner-radius morphing (28.dp -> 18.dp). Designed for reuse across Phone, Tablet, and TV.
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
    contentPaddingHorizontal: Dp = 16.dp,
    contentPaddingVertical: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.96f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "expressiveCardScale",
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed && onClick != null) pressedCornerRadius else restingCornerRadius,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "expressiveCardCorner",
    )

    val shape = RoundedCornerShape(cornerRadius)
    val border = BorderStroke(1.dp, borderColor)

    if (onClick != null) {
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = shape,
            color = containerColor,
            border = border,
            modifier = modifier
                .fillMaxWidth()
                .scale(scale),
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = contentPaddingHorizontal,
                    vertical = contentPaddingVertical,
                ),
                content = content,
            )
        }
    } else {
        Surface(
            shape = shape,
            color = containerColor,
            border = border,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = contentPaddingHorizontal,
                    vertical = contentPaddingVertical,
                ),
                content = content,
            )
        }
    }
}

@Composable
fun ExpressiveSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = title,
            color = WeatherYouExpressiveTokens.primaryContentColor().copy(alpha = 0.88f),
            style = WeatherYouExpressiveTokens.SectionTitleStyle,
            modifier = Modifier.weight(1f),
        )
        if (trailingAction != null) {
            trailingAction()
        }
    }
}

/**
 * Staggered Material 3 Expressive spatial spring entrance wrapper.
 * Animates translationY, scale, and alpha with genuine spring overshoot per item index.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveStaggeredEntrance(
    index: Int,
    animationKey: Any,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val progress = remember(animationKey) { Animatable(0f) }
    val spatialSpec = WeatherYouExpressiveTokens.defaultSpatialSpec<Float>()

    LaunchedEffect(animationKey) {
        delay((index.coerceAtMost(8) * 55L))
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spatialSpec,
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * 28.dp.toPx()
            val s = 0.94f + (0.06f * p)
            scaleX = s
            scaleY = s
        },
    ) {
        content()
    }
}
