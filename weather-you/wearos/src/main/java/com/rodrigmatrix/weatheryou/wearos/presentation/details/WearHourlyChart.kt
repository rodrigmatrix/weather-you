package com.rodrigmatrix.weatheryou.wearos.presentation.details

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Text
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WearPanel
import com.rodrigmatrix.weatheryou.wearos.presentation.components.WearSkyColors
import com.rodrigmatrix.weatheryou.wearos.presentation.components.wearNumberStyle
import com.rodrigmatrix.weatheryou.wearos.presentation.home.formatShortWatchHour
import com.rodrigmatrix.weatheryou.wearos.presentation.home.rememberWearReveal
import org.joda.time.DateTime

/** Values of the next hours. [range] fixes the ends of the scale, otherwise it follows the values. */
class WearChart(
    val values: List<Float>,
    val times: List<DateTime>,
    val color: Color,
    val isBars: Boolean = false,
    val range: ClosedFloatingPointRange<Float>? = null,
    val format: @Composable (Float) -> String,
)

/** Tap an hour to read its value. Dragging is left to scrolling and swiping back. */
@Composable
fun WearHourlyChart(chart: WearChart, modifier: Modifier = Modifier) {
    if (chart.values.size < 2) return
    val context = LocalContext.current
    val times = chart.times
    var selected by remember(times.first(), chart.values.size) { mutableIntStateOf(0) }
    val reveal = rememberWearReveal(times.first())
    val primary = WearSkyColors.primary
    val muted = WearSkyColors.muted
    val track = WearSkyColors.track

    WearPanel(modifier) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = times[selected].formatShortWatchHour(context),
                color = muted,
                style = wearNumberStyle(12, FontWeight.Medium),
            )
            Text(
                text = chart.format(chart.values[selected]),
                color = primary,
                style = wearNumberStyle(12),
            )
        }
        Spacer(Modifier.height(6.dp))
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .pointerInput(chart.values.size) {
                    detectTapGestures { tap ->
                        selected = (tap.x / size.width * chart.values.size).toInt().coerceIn(chart.values.indices)
                    }
                },
        ) {
            val low = chart.range?.start ?: chart.values.min()
            val high = chart.range?.endInclusive ?: chart.values.max()
            val span = (high - low).coerceAtLeast(0.1f)
            val inset = 5.dp.toPx()
            val room = size.height - inset * 2
            val step = size.width / chart.values.size
            fun x(index: Int) = step * (index + 0.5f)
            fun y(index: Int): Float {
                val share = ((chart.values[index] - low) / span).coerceIn(0f, 1f)
                return size.height - inset - share * room * reveal.value.coerceIn(0f, 1f)
            }

            if (chart.isBars) {
                val width = step * 0.62f
                chart.values.indices.forEach { index ->
                    val top = y(index).coerceAtMost(size.height - 3.dp.toPx())
                    drawRoundRect(
                        color = if (index == selected) primary else chart.color.copy(alpha = 0.8f),
                        topLeft = Offset(x(index) - width / 2, top),
                        size = Size(width, size.height - top),
                        cornerRadius = CornerRadius(width / 2),
                    )
                }
            } else {
                val line = Path()
                chart.values.indices.forEach { index ->
                    if (index == 0) {
                        line.moveTo(x(0), y(0))
                    } else {
                        val middle = (x(index - 1) + x(index)) / 2
                        line.cubicTo(middle, y(index - 1), middle, y(index), x(index), y(index))
                    }
                }
                val area = Path().apply {
                    addPath(line)
                    lineTo(x(chart.values.lastIndex), size.height)
                    lineTo(x(0), size.height)
                    close()
                }
                drawPath(area, Brush.verticalGradient(listOf(chart.color.copy(alpha = 0.35f), Color.Transparent)))
                drawLine(
                    color = track,
                    start = Offset(x(selected), 0f),
                    end = Offset(x(selected), size.height),
                    strokeWidth = 1.dp.toPx(),
                )
                drawPath(line, chart.color, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawCircle(primary, 4.dp.toPx(), Offset(x(selected), y(selected)))
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf(0, 1, 2, 3).map { it * chart.values.size / 4 }.forEach { index ->
                Text(
                    text = times[index].formatShortWatchHour(context),
                    color = muted,
                    style = wearNumberStyle(10, FontWeight.Normal),
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
