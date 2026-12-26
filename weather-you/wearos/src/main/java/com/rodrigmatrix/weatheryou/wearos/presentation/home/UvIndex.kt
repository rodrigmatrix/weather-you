package com.rodrigmatrix.weatheryou.wearos.presentation.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.wearos.presentation.extension.uvIndexStringRes
import com.rodrigmatrix.weatheryou.wearos.theme.UnIndexGradientColorList
import com.rodrigmatrix.weatheryou.wearos.theme.WearFrostedCardBorder
import com.rodrigmatrix.weatheryou.wearos.theme.WearFrostedCardColor
import kotlin.math.roundToInt

@Composable
fun UvIndex(
    uvIndex: Double,
    modifier: Modifier = Modifier,
    transformation: SurfaceTransformation? = null,
) {
    val isSkyActive = WeatherYouAppState.appSettings.enableWeatherAnimations
    val primaryColor = if (isSkyActive) Color.White else MaterialTheme.colorScheme.onSurface
    val mutedColor = if (isSkyActive) {
        WeatherYouExpressiveTokens.SkyMutedText
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val uvFraction by animateFloatAsState(
        targetValue = (uvIndex / 11.0).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "wearUvFraction",
    )
    val severityRes = uvIndex.roundToInt().coerceIn(0, 10).uvIndexStringRes()

    Card(
        onClick = {},
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSkyActive) WearFrostedCardColor else MaterialTheme.colorScheme.surfaceContainer,
            contentColor = primaryColor,
        ),
        border = if (isSkyActive) BorderStroke(1.dp, WearFrostedCardBorder) else null,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        transformation = transformation,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.Rounded.WbSunny,
                contentDescription = stringResource(R.string.uv_index),
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.uv_index),
                style = MaterialTheme.typography.labelSmall,
                color = mutedColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(4.dp))

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = uvIndex.roundToInt().toString(),
                color = primaryColor,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 22.sp,
                    fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
            )
            Text(
                text = stringResource(severityRes),
                color = mutedColor,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
        ) {
            val barStroke = 6.dp.toPx()
            val cy = size.height / 2f
            val pad = barStroke / 2f
            drawLine(
                brush = Brush.horizontalGradient(colors = UnIndexGradientColorList),
                start = Offset(pad, cy),
                end = Offset(size.width - pad, cy),
                strokeWidth = barStroke,
                cap = StrokeCap.Round,
            )
            val dotX = pad + uvFraction * (size.width - pad * 2f)
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = 6.5.dp.toPx(),
                center = Offset(dotX, cy),
            )
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = Offset(dotX, cy),
            )
        }
    }
}
