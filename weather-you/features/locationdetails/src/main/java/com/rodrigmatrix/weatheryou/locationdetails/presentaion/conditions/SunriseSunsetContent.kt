package com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.details.SunriseSunsetVisualizer
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherLocation
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.weatherTextColor
import com.rodrigmatrix.weatheryou.core.extensions.getDateTimeFromTimezone
import com.rodrigmatrix.weatheryou.core.extensions.getHourWithMinutesString
import com.rodrigmatrix.weatheryou.core.extensions.getHoursAndMinutesDiff
import com.rodrigmatrix.weatheryou.core.extensions.getLocalTime
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation

@Composable
fun SunriseSunsetContent(
    weatherLocation: WeatherLocation,
    day: WeatherDay,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isToday = weatherLocation.days.indexOf(day) == 0
    val sunrise = if (isToday) weatherLocation.sunrise else day.sunrise
    val sunset = if (isToday) weatherLocation.sunset else day.sunset
    val currentTime = if (isToday) {
        weatherLocation.timeZone.getDateTimeFromTimezone()
    } else {
        day.dateTime
    }
    val (dayLengthHours, dayLengthMinutes) = sunrise.getHoursAndMinutesDiff(sunset)

    Column(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = sunrise.getHourWithMinutesString(context),
                style = WeatherYouTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = WeatherYouTheme.colorScheme.onBackground,
            )
            Text(
                text = "${stringResource(R.string.sunrise)}  •  ${stringResource(R.string.sunset)} ${sunset.getHourWithMinutesString(context)}",
                style = WeatherYouTheme.typography.bodyMedium,
                color = WeatherYouTheme.colorScheme.weatherTextColor,
            )
        }

        Spacer(Modifier.height(28.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SunriseSunsetVisualizer(
                sunriseHour = sunrise.hourOfDay,
                sunsetHour = sunset.hourOfDay,
                isDaylight = if (isToday) weatherLocation.isDaylight else false,
                currentHour = if (isToday) currentTime.getLocalTime().hourOfDay else 0,
                modifier = Modifier.height(150.dp),
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.sunrise),
                        style = WeatherYouTheme.typography.bodySmall,
                        color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                    Text(
                        text = sunrise.getHourWithMinutesString(context),
                        style = WeatherYouTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = WeatherYouTheme.colorScheme.onBackground,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.sunset),
                        style = WeatherYouTheme.typography.bodySmall,
                        color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                    Text(
                        text = sunset.getHourWithMinutesString(context),
                        style = WeatherYouTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = WeatherYouTheme.colorScheme.onBackground,
                    )
                }
            }
        }

        if (dayLengthHours > 0 || dayLengthMinutes > 0) {
            Spacer(Modifier.height(16.dp))
            val dayLengthString = if (dayLengthHours > 0) {
                stringResource(R.string.hours_minutes_x_y, dayLengthHours, dayLengthMinutes)
            } else {
                stringResource(R.string.minutes_x, dayLengthMinutes)
            }
            Text(
                text = stringResource(R.string.length_of_day) + " " + dayLengthString,
                style = WeatherYouTheme.typography.bodyLarge,
                color = WeatherYouTheme.colorScheme.weatherTextColor,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        Spacer(Modifier.height(20.dp))
        HorizontalDivider(
            color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.12f),
        )
        Spacer(Modifier.height(12.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SolarScheduleRow(
                label = stringResource(R.string.solar_noon),
                value = day.solarNoon.getHourWithMinutesString(context),
            )
            SolarScheduleRow(
                label = stringResource(R.string.solar_midnight),
                value = day.solarMidnight.getHourWithMinutesString(context),
            )
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(
                color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.12f),
            )
            Spacer(Modifier.height(8.dp))
            SolarScheduleRow(
                label = stringResource(R.string.civil_twilight),
                value = "${day.sunriseCivil.getHourWithMinutesString(context)} – ${day.sunsetCivil.getHourWithMinutesString(context)}",
            )
            SolarScheduleRow(
                label = stringResource(R.string.nautical_twilight),
                value = "${day.sunriseNautical.getHourWithMinutesString(context)} – ${day.sunsetNautical.getHourWithMinutesString(context)}",
            )
            SolarScheduleRow(
                label = stringResource(R.string.astronomical_twilight),
                value = "${day.sunriseAstronomical.getHourWithMinutesString(context)} – ${day.sunsetAstronomical.getHourWithMinutesString(context)}",
            )
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun SolarScheduleRow(
    label: String,
    value: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = WeatherYouTheme.typography.bodyMedium,
            color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.78f),
        )
        Text(
            text = value,
            style = WeatherYouTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = WeatherYouTheme.colorScheme.onBackground,
        )
    }
}

@Preview
@Composable
private fun SunriseSunsetContentPreview() {
    WeatherYouTheme {
        SunriseSunsetContent(
            weatherLocation = PreviewWeatherLocation,
            day = PreviewWeatherLocation.days.first(),
        )
    }
}
