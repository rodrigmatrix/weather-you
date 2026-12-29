package com.rodrigmatrix.weatheryou.tv.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardBorder
import androidx.tv.material3.CardColors
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.CardGlow
import androidx.tv.material3.CardScale
import androidx.tv.material3.CardShape
import androidx.tv.material3.Glow
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme

@Composable
fun TvCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = { },
    onLongClick: (() -> Unit)? = null,
    shape: CardShape = CardDefaults.shape(RoundedCornerShape(24.dp)),
    colors: CardColors = CardDefaults.colors(
        containerColor = if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
            Color(0x520C182E)
        } else {
            WeatherYouTheme.colorScheme.surfaceContainerHigh
        },
        contentColor = if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
            Color.White
        } else {
            WeatherYouTheme.colorScheme.onSurface
        },
        focusedContainerColor = if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
            Color(0x88142544)
        } else {
            WeatherYouTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        },
        focusedContentColor = if (WeatherYouTheme.themeSettings.showWeatherAnimations) {
            Color.White
        } else {
            WeatherYouTheme.colorScheme.onSurface
        },
    ),
    scale: CardScale = CardDefaults.scale(
        focusedScale = 1.035f,
    ),
    border: CardBorder = CardDefaults.border(
        border = Border(
            border = BorderStroke(
                width = 1.dp,
                color = WeatherYouTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            ),
            shape = RoundedCornerShape(24.dp),
        ),
        focusedBorder = Border(
            border = BorderStroke(
                width = 2.dp,
                color = WeatherYouTheme.colorScheme.primary,
            ),
            shape = RoundedCornerShape(24.dp),
        ),
    ),
    glow: CardGlow = CardDefaults.glow(
        focusedGlow = Glow(
            elevationColor = WeatherYouTheme.colorScheme.primary.copy(alpha = 0.30f),
            elevation = 8.dp,
        ),
    ),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        onLongClick = onLongClick,
        shape = shape,
        colors = colors,
        scale = scale,
        border = border,
        glow = glow,
        interactionSource = interactionSource,
        content = content,
    )
}