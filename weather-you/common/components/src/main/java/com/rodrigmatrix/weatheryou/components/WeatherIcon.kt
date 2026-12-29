package com.rodrigmatrix.weatheryou.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.res.painterResource
import com.airbnb.lottie.compose.*
import com.rodrigmatrix.weatheryou.components.extensions.getAnimatedIcon
import com.rodrigmatrix.weatheryou.components.extensions.getStaticIcon
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition

/**
 * Takes some of each colour's own blue away from it. White clouds and pale rain turn slate, while the sun and
 * lightning, which have almost no blue, stay as they are.
 */
private val PaleToSlate = Paint().apply {
    colorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1f, 0f, -0.32f, 0f, 0f,
                0f, 1f, -0.26f, 0f, 0f,
                0f, 0f, 0.82f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )
}

/** Keeps the pale parts of a weather icon visible on a light surface. */
private fun Modifier.onLightSurface() = drawWithContent {
    drawIntoCanvas { canvas ->
        canvas.saveLayer(Rect(0f, 0f, size.width, size.height), PaleToSlate)
        drawContent()
        canvas.restore()
    }
}

/** @param onSky true where a sky is always painted behind the icon, whatever the theme is. */
@Composable
fun WeatherIcon(
    weatherCondition: WeatherCondition,
    isDaylight: Boolean,
    modifier: Modifier = Modifier,
    alwaysStatic: Boolean = false,
    contentDescription: String? = null,
    onSky: Boolean = WeatherYouExpressiveTokens.isSkyBackdropActive(),
) {
    val iconModifier = if (onSky || WeatherYouTheme.isDarkTheme) modifier else modifier.onLightSurface()
    if (alwaysStatic.not()) {
        val composition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(weatherCondition.getAnimatedIcon(isDaylight))
        )
        LottieAnimation(
            composition = composition,
            iterations = LottieConstants.IterateForever,
            modifier = iconModifier
        )
    } else {
        Image(
            painter = painterResource(weatherCondition.getStaticIcon(isDaylight)),
            contentDescription = contentDescription,
            modifier = iconModifier
        )
    }
}