package com.rodrigmatrix.weatheryou.wearos.presentation.home

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.core.extensions.getHourString
import com.rodrigmatrix.weatheryou.core.extensions.percentageString
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.core.state.WeatherYouAppState
import com.rodrigmatrix.weatheryou.domain.model.WeatherHour
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WeatherIcon
import org.joda.time.DateTime

@Composable
fun WeatherHour(
    weatherHour: WeatherHour,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isSkyActive = WeatherYouAppState.appSettings.enableWeatherAnimations
    val primaryColor = if (isSkyActive) Color.White else MaterialTheme.colorScheme.onSurface
    val mutedColor = if (isSkyActive) {
        WeatherYouExpressiveTokens.SkyMutedText
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val shortHour = remember(weatherHour.dateTime, context) {
        weatherHour.dateTime.formatShortWatchHour(context)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier,
    ) {
        Text(
            text = shortHour,
            color = mutedColor,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )

        WeatherIcon(
            weatherCondition = weatherHour.weatherCondition,
            isDaylight = weatherHour.isDaylight,
            alwaysStatic = true,
            modifier = Modifier.size(22.dp),
        )

        if (weatherHour.precipitationProbability > 10.0) {
            Text(
                text = weatherHour.precipitationProbability.percentageString(),
                color = WeatherYouExpressiveTokens.RainBlue,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
                softWrap = false,
            )
        } else {
            Spacer(Modifier.height(11.dp))
        }

        Text(
            text = weatherHour.temperature.temperatureString(),
            color = primaryColor,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
            softWrap = false,
        )
    }
}

internal fun DateTime.formatShortWatchHour(context: Context): String {
    return try {
        val localTime = toLocalTime()
        if (DateFormat.is24HourFormat(context)) {
            localTime.toString("HH") + "h"
        } else {
            localTime.toString("ha").lowercase()
        }
    } catch (_: Exception) {
        getHourString(context)
    }
}
