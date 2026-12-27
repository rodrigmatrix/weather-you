package com.rodrigmatrix.weatheryou.widgets.weather.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.SweepGradient
import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withRotation
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import com.rodrigmatrix.weatheryou.components.details.extensions.uvIndexStringRes
import com.rodrigmatrix.weatheryou.core.extensions.windDirectionRes
import com.rodrigmatrix.weatheryou.domain.model.MoonPhase
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.weather.utils.localNow
import com.rodrigmatrix.weatheryou.widgets.weather.utils.nextSunEvent
import org.joda.time.DateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import com.rodrigmatrix.weatheryou.components.R as ComponentsR
import com.rodrigmatrix.weatheryou.domain.R as DomainR

/** The next sunrise or sunset, and how far the sun has come today. */
@Composable
internal fun SunContent(weather: WeatherLocation) {
    val context = LocalContext.current
    val event = weather.nextSunEvent(weather.localNow())
    val sunrise = context.getString(DomainR.string.sunrise)
    val sunset = context.getString(DomainR.string.sunset)
    InstrumentContent(
        label = if (event.isSunrise) sunrise else sunset,
        value = event.time.clockTime(context),
        detail = "${if (event.isSunrise) sunset else sunrise} ${event.other.clockTime(context)}",
        ratio = 1.8f,
        isTinted = true,
        art = { sunBitmap(it, event.progress) },
    )
}

@Composable
internal fun WindContent(weather: WeatherLocation) {
    val context = LocalContext.current
    val gusts = "${context.getString(DomainR.string.gusts)} ${weather.windGust.windString(context)}"
    val direction = context.getString(weather.windDirection.windDirectionRes())
    InstrumentContent(
        label = "${context.getString(DomainR.string.wind)} · $direction",
        value = weather.windSpeed.windString(context),
        detail = gusts.takeIf { weather.windGust > weather.windSpeed } ?: weather.shortName,
        isTinted = true,
        art = { compassBitmap(it, weather.windDirection.toFloat()) },
    )
}

@Composable
internal fun UvContent(weather: WeatherLocation) {
    val context = LocalContext.current
    val index = weather.uvIndex.roundToInt().coerceAtLeast(0)
    InstrumentContent(
        label = context.getString(DomainR.string.uv_index),
        value = "$index ${context.getString(index.uvIndexStringRes())}",
        detail = weather.shortName,
        art = { gaugeBitmap(it, (index / MAX_UV).coerceAtMost(1f)) },
    )
}

@Composable
internal fun MoonContent(weather: WeatherLocation) {
    val context = LocalContext.current
    val now = weather.localNow()
    val day = weather.days.find { it.dateTime.toLocalDate() == now.toLocalDate() } ?: weather.days.firstOrNull()
    val phase = day?.moonPhase ?: return Message(context.getString(com.rodrigmatrix.weatheryou.widgets.R.string.widget_no_data))
    InstrumentContent(
        label = context.getString(DomainR.string.moon),
        value = context.getString(phase.title),
        detail = day.moonrise?.let { "${context.getString(DomainR.string.moonrise)} ${it.clockTime(context)}" } ?: weather.shortName,
        art = { moonBitmap(context, it, phase) },
    )
}

private const val MAX_UV = 11f
private const val LONG_VALUE = 11

/** A drawing with one value: beside it when there is room, under it in a square, and alone when tiny. */
@Composable
private fun InstrumentContent(
    label: String,
    value: String,
    detail: String,
    art: (height: Int) -> Bitmap,
    ratio: Float = 1f,
    isTinted: Boolean = false,
) {
    val size = LocalSize.current
    val colors = LocalWidgetColors.current
    val isShort = size.height < OneRow
    val isWide = size.width >= Narrow || isShort
    val padding = if (isShort) 10.dp else 16.dp
    val artHeight = when {
        isWide -> min(size.height - padding * 2, (size.width * 0.42f - padding) / ratio)
        else -> min(size.height - padding * 2 - 72.dp, (size.width - padding * 2) / ratio)
    }.coerceIn(24.dp, 220.dp)
    val drawing = @Composable {
        Image(
            provider = ImageProvider(art(artHeight.value.toPx(LocalContext.current.resources.displayMetrics.density).coerceAtMost(480))),
            contentDescription = null,
            colorFilter = if (isTinted) ColorFilter.tint(colors.accent) else null,
            modifier = GlanceModifier.width(artHeight * ratio).height(artHeight),
        )
    }
    val text = @Composable { valueSize: Float ->
        WidgetText(label, 13f, color = colors.muted, weight = FontWeight.Medium)
        WidgetText(value, if (value.length > LONG_VALUE) valueSize * 0.8f else valueSize)
        if (!isShort) WidgetText(detail, 13f, color = colors.muted, weight = FontWeight.Medium)
    }
    if (isWide) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = GlanceModifier.fillMaxSize().padding(padding),
        ) {
            drawing()
            Spacer(GlanceModifier.width(if (isShort) 8.dp else 16.dp))
            Column(GlanceModifier.defaultWeight()) { text(if (isShort) 16f else 24f) }
        }
    } else {
        Column(
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = GlanceModifier.fillMaxSize().padding(horizontal = 12.dp, vertical = padding),
        ) {
            drawing()
            Spacer(GlanceModifier.height(4.dp))
            text(18f)
        }
    }
}

@get:StringRes
private val MoonPhase.title
    get() = when (this) {
        MoonPhase.New -> DomainR.string.moon_phase_new
        MoonPhase.WaxingCrescent -> DomainR.string.moon_phase_waxing_crescent
        MoonPhase.FirstQuarter -> DomainR.string.moon_phase_first_quarter
        MoonPhase.WaxingGibbous -> DomainR.string.moon_phase_waxing_gibbous
        MoonPhase.Full -> DomainR.string.moon_phase_full
        MoonPhase.WaningGibbous -> DomainR.string.moon_phase_waning_gibbous
        MoonPhase.ThirdQuarter -> DomainR.string.moon_phase_third_quarter
        MoonPhase.WaningCrescent -> DomainR.string.moon_phase_waning_crescent
    }

private fun DateTime.clockTime(context: Context): String =
    toString(if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a", context.resources.configuration.locales[0])

private fun stroke(width: Float, alpha: Int = 255) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeWidth = width
    strokeCap = Paint.Cap.ROUND
    color = android.graphics.Color.WHITE
    this.alpha = alpha
}

private fun fill() = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }

/** The sun's way over the horizon. White, ready to be tinted. No sun at night, when [progress] is null. */
private fun sunBitmap(height: Int, progress: Float?): Bitmap {
    val h = height.toFloat()
    val bitmap = createBitmap((h * 1.8f).roundToInt(), height)
    val canvas = Canvas(bitmap)
    val w = bitmap.width.toFloat()
    val line = h * 0.07f
    val sun = h * 0.13f
    val horizon = h * 0.88f
    val radiusX = w / 2 - sun
    val radiusY = horizon - sun * 1.4f
    val oval = RectF(w / 2 - radiusX, horizon - radiusY, w / 2 + radiusX, horizon + radiusY)
    canvas.drawArc(oval, 180f, 180f, false, stroke(line, alpha = 80))
    canvas.drawLine(line, horizon, w - line, horizon, stroke(line * 0.6f, alpha = 80))
    if (progress != null) {
        canvas.drawArc(oval, 180f, 180f * progress, false, stroke(line))
        val angle = PI * (1 + progress)
        canvas.drawCircle((w / 2 + radiusX * cos(angle)).toFloat(), (horizon + radiusY * sin(angle)).toFloat(), sun, fill())
    }
    return bitmap
}

/** A compass with an arrow. White, ready to be tinted. */
private fun compassBitmap(size: Int, degrees: Float): Bitmap {
    val bitmap = createBitmap(size, size)
    val canvas = Canvas(bitmap)
    val c = size / 2f
    for (tick in 0 until 24) {
        val isMain = tick % 6 == 0
        canvas.withRotation(tick * 15f, c, c) {
            drawLine(c, size * 0.04f, c, size * if (isMain) 0.13f else 0.09f, stroke(size * 0.025f, alpha = if (isMain) 255 else 110))
        }
    }
    canvas.withRotation(degrees, c, c) {
        val arrow = Path().apply {
            moveTo(c, size * 0.2f)
            lineTo(c + size * 0.17f, size * 0.74f)
            lineTo(c, size * 0.63f)
            lineTo(c - size * 0.17f, size * 0.74f)
            close()
        }
        drawPath(arrow, fill())
        drawPath(arrow, stroke(size * 0.05f).apply { strokeJoin = Paint.Join.ROUND })
    }
    return bitmap
}

private val uvColors = intArrayOf(0xFF6BD08A.toInt(), 0xFFFFD25A.toInt(), 0xFFFF9A4D.toInt(), 0xFFF0605A.toInt(), 0xFFB57BEE.toInt())

/** An open ring from green to purple with a dot at [share]. */
private fun gaugeBitmap(size: Int, share: Float): Bitmap {
    val bitmap = createBitmap(size, size)
    val canvas = Canvas(bitmap)
    val c = size / 2f
    val line = size * 0.13f
    val radius = c - line * 0.8f
    canvas.withRotation(135f, c, c) {
        val paint = stroke(line).apply {
            shader = SweepGradient(c, c, uvColors, floatArrayOf(0f, 0.2f, 0.4f, 0.58f, 0.75f))
            // A round start would take its color from the end of the gradient.
            strokeCap = Paint.Cap.BUTT
        }
        val oval = RectF(c - radius, c - radius, c + radius, c + radius)
        drawArc(oval, 0f, 270f, false, paint)
        drawCircle(c + radius, c, line / 2, fill().apply { color = uvColors.first() })
        drawCircle(c, c - radius, line / 2, fill().apply { color = uvColors.last() })
        val angle = share * 1.5 * PI
        val x = (c + radius * cos(angle)).toFloat()
        val y = (c + radius * sin(angle)).toFloat()
        drawCircle(x, y, line * 0.78f, fill())
        drawCircle(x, y, line * 0.42f, fill().apply { color = 0xFF1B2A41.toInt() })
    }
    return bitmap
}

/** How much of the disc is lit, from new (0) to full (1). */
private val MoonPhase.lit
    get() = when (this) {
        MoonPhase.New -> 0f
        MoonPhase.WaxingCrescent, MoonPhase.WaningCrescent -> 0.22f
        MoonPhase.FirstQuarter, MoonPhase.ThirdQuarter -> 0.5f
        MoonPhase.WaxingGibbous, MoonPhase.WaningGibbous -> 0.84f
        MoonPhase.Full -> 1f
    }

private val MoonPhase.isWaning
    get() = this == MoonPhase.WaningGibbous || this == MoonPhase.ThirdQuarter || this == MoonPhase.WaningCrescent

private fun moonBitmap(context: Context, size: Int, phase: MoonPhase): Bitmap {
    val bitmap = createBitmap(size, size)
    val canvas = Canvas(bitmap)
    val c = size / 2f
    val disc = RectF(0f, 0f, size.toFloat(), size.toFloat())
    canvas.drawCircle(c, c, c - 1, fill())
    BitmapFactory.decodeResource(context.resources, ComponentsR.drawable.img_moon_surface)?.let { surface ->
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(surface, null, disc, paint)
    }
    if (phase.lit == 1f) return bitmap
    // The dark side: half the disc, plus or minus the bulge of the line between light and dark.
    val bulge = c * (1 - 2 * phase.lit)
    val shadow = Path().apply {
        arcTo(disc, 90f, 180f, true)
        val edge = RectF(c - kotlin.math.abs(bulge), 0f, c + kotlin.math.abs(bulge), size.toFloat())
        arcTo(edge, 270f, if (bulge >= 0) 180f else -180f, false)
        close()
    }
    canvas.withRotation(if (phase.isWaning) 180f else 0f, c, c) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xD90B1220.toInt()
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
        }
        drawPath(shadow, paint)
    }
    return bitmap
}
