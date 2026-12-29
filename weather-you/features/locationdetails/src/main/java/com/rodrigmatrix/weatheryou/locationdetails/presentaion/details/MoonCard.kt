package com.rodrigmatrix.weatheryou.locationdetails.presentaion.details

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.WeatherYouCard
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.weatherTextColor
import com.rodrigmatrix.weatheryou.core.extensions.getHourWithMinutesString
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import org.joda.time.DateTime

@Composable
fun MoonCard(
    moonPhase: MoonPhase,
    moonrise: DateTime?,
    moonset: DateTime?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    WeatherYouCard(modifier = modifier) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(
                            com.rodrigmatrix.weatheryou.weathericons.R.drawable.ic_weather_night
                        ),
                        contentDescription = stringResource(R.string.moon),
                        tint = WeatherYouTheme.colorScheme.weatherTextColor,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.moon),
                        color = WeatherYouTheme.colorScheme.weatherTextColor,
                        style = WeatherYouTheme.typography.titleMedium,
                    )
                }
                Text(
                    text = moonPhase.asString(),
                    color = WeatherYouTheme.colorScheme.weatherTextColor,
                    style = WeatherYouTheme.typography.titleLarge,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${stringResource(R.string.moonrise)}: ${moonrise?.getHourWithMinutesString(context) ?: "—"}",
                        color = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.85f),
                        style = WeatherYouTheme.typography.bodySmall,
                    )
                    Text(
                        text = "${stringResource(R.string.moonset)}: ${moonset?.getHourWithMinutesString(context) ?: "—"}",
                        color = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.85f),
                        style = WeatherYouTheme.typography.bodySmall,
                    )
                }
                MoonPhaseIcon(
                    moonPhase = moonPhase,
                    modifier = Modifier.size(64.dp),
                )
            }
        }
    }
}

@Composable
private fun MoonPhaseIcon(
    moonPhase: MoonPhase,
    modifier: Modifier = Modifier,
) {
    val litColor = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.92f)
    val darkColor = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.14f)
    val rimColor = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.35f)
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f - 2.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        val circlePath = Path().apply {
            addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
        }
        drawCircle(color = darkColor, radius = radius, center = center)
        clipPath(circlePath) {
            when (moonPhase) {
                MoonPhase.New -> Unit
                MoonPhase.Full -> drawCircle(color = litColor, radius = radius, center = center)
                MoonPhase.FirstQuarter -> drawRect(
                    color = litColor,
                    topLeft = Offset(center.x, 0f),
                )
                MoonPhase.ThirdQuarter -> drawRect(
                    color = litColor,
                    topLeft = Offset.Zero,
                    size = Size(center.x, size.height),
                )
                MoonPhase.WaxingCrescent -> {
                    drawCircle(color = litColor, radius = radius, center = Offset(center.x + radius * 0.55f, center.y))
                }
                MoonPhase.WaningCrescent -> {
                    drawCircle(color = litColor, radius = radius, center = Offset(center.x - radius * 0.55f, center.y))
                }
                MoonPhase.WaxingGibbous -> {
                    drawCircle(color = litColor, radius = radius, center = center)
                    drawCircle(color = darkColor, radius = radius, center = Offset(center.x - radius * 1.35f, center.y))
                }
                MoonPhase.WaningGibbous -> {
                    drawCircle(color = litColor, radius = radius, center = center)
                    drawCircle(color = darkColor, radius = radius, center = Offset(center.x + radius * 1.35f, center.y))
                }
            }
        }
        drawCircle(
            color = rimColor,
            radius = radius,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )
    }
}

@Composable
private fun MoonPhase.asString(): String = stringResource(
    when (this) {
        MoonPhase.New -> R.string.moon_phase_new
        MoonPhase.WaxingCrescent -> R.string.moon_phase_waxing_crescent
        MoonPhase.FirstQuarter -> R.string.moon_phase_first_quarter
        MoonPhase.WaxingGibbous -> R.string.moon_phase_waxing_gibbous
        MoonPhase.Full -> R.string.moon_phase_full
        MoonPhase.WaningGibbous -> R.string.moon_phase_waning_gibbous
        MoonPhase.ThirdQuarter -> R.string.moon_phase_third_quarter
        MoonPhase.WaningCrescent -> R.string.moon_phase_waning_crescent
    }
)

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MoonCardPreview() {
    WeatherYouTheme {
        MoonCard(
            moonPhase = MoonPhase.WaxingGibbous,
            moonrise = DateTime.now().withTime(16, 40, 0, 0),
            moonset = DateTime.now().withTime(4, 15, 0, 0),
        )
    }
}
