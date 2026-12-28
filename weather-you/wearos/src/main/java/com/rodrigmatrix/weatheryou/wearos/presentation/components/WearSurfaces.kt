package com.rodrigmatrix.weatheryou.wearos.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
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
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWeatherSkyBackdrop
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.wearos.theme.WearFrostedCardBorder
import com.rodrigmatrix.weatheryou.wearos.theme.WearFrostedCardColor

/** Colors for content that sits on the moving sky, or on black when Sky mode is off. */
object WearSkyColors {
    private val isSkyActive: Boolean
        @Composable get() = WeatherYouAppState.appSettings.enableWeatherAnimations

    val primary: Color
        @Composable get() = if (isSkyActive) Color.White else MaterialTheme.colorScheme.onSurface
    val muted: Color
        @Composable get() = if (isSkyActive) WeatherYouExpressiveTokens.SkyMutedText else MaterialTheme.colorScheme.onSurfaceVariant
    val track: Color
        @Composable get() = if (isSkyActive) WeatherYouExpressiveTokens.SkyTrack else MaterialTheme.colorScheme.outlineVariant
    val card: Color
        @Composable get() = if (isSkyActive) WearFrostedCardColor else MaterialTheme.colorScheme.surfaceContainer
    val cardBorder: BorderStroke?
        @Composable get() = if (isSkyActive) BorderStroke(1.dp, WearFrostedCardBorder) else null
}

internal fun wearNumberStyle(size: Int, weight: FontWeight = FontWeight.Bold) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size + 2).sp,
    fontFeatureSettings = "tnum",
)

/** The sky of [weatherLocation] with a dark tint that keeps text readable. */
@Composable
fun WearSkyBackground(
    weatherLocation: WeatherLocation,
    content: @Composable BoxScope.() -> Unit,
) {
    val isRound = LocalConfiguration.current.isScreenRound
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(if (isRound) Modifier.clip(CircleShape) else Modifier)
            .background(Color.Black),
    ) {
        if (WeatherYouAppState.appSettings.enableWeatherAnimations) {
            ExpressiveWeatherSkyBackdrop(
                condition = weatherLocation.currentCondition,
                isDaylight = weatherLocation.isDaylight,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(Color(0x52000000), Color(0x24000000), Color(0xA6000000))),
                    ),
            )
        }
        content()
    }
}

/** Half-width card with one reading. Two of them share a row on the home screen. */
@Composable
fun WearMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    caption: String,
    onClick: () -> Unit,
    transformation: SurfaceTransformation,
    modifier: Modifier = Modifier,
    iconColor: Color = MaterialTheme.colorScheme.primary,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = WearSkyColors.card,
            contentColor = WearSkyColors.primary,
        ),
        border = WearSkyColors.cardBorder,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
        transformation = transformation,
    ) {
        Text(
            text = label,
            color = WearSkyColors.muted,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            letterSpacing = 0.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = value,
                color = WearSkyColors.primary,
                style = wearNumberStyle(14),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.weight(1f),
            )
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.height(1.dp))
        Text(
            text = caption,
            color = WearSkyColors.muted,
            style = wearNumberStyle(10, FontWeight.Normal),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Card for the detail pages, where nothing happens on tap. */
@Composable
fun WearPanel(
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    val border = WearSkyColors.cardBorder
    Column(
        verticalArrangement = verticalArrangement,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(WearSkyColors.card)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        content = content,
    )
}
