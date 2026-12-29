package com.rodrigmatrix.weatheryou.components.airquality

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.AirQuality
import kotlin.math.roundToInt

/** The six steps of the US EPA air quality index, from cleanest to most polluted. */
enum class AirQualityLevel(
    @StringRes val title: Int,
    @StringRes val advice: Int,
    val color: Color,
) {
    Good(R.string.air_quality_good, R.string.air_quality_good_advice, Color(0xFF4ADE80)),
    Moderate(R.string.air_quality_moderate, R.string.air_quality_moderate_advice, Color(0xFFFACC15)),
    Sensitive(R.string.air_quality_sensitive, R.string.air_quality_sensitive_advice, Color(0xFFFB923C)),
    Unhealthy(R.string.air_quality_unhealthy, R.string.air_quality_unhealthy_advice, Color(0xFFF87171)),
    VeryUnhealthy(R.string.air_quality_very_unhealthy, R.string.air_quality_very_unhealthy_advice, Color(0xFFC084FC)),
    Hazardous(R.string.air_quality_hazardous, R.string.air_quality_hazardous_advice, Color(0xFFBE123C)),
}

val AirQuality.level: AirQualityLevel
    get() = AirQualityLevel.entries[(usEpaIndex - 1).coerceIn(AirQualityLevel.entries.indices)]

/** One measured pollutant. [guideline] is the 2021 World Health Organization value in µg/m³. */
enum class Pollutant(
    val symbol: String,
    @StringRes val title: Int,
    val guideline: Double,
    val amount: (AirQuality) -> Double,
) {
    FineParticles("PM2.5", R.string.pollutant_fine_particles, 15.0, { it.pm2_5 }),
    CoarseParticles("PM10", R.string.pollutant_coarse_particles, 45.0, { it.pm10 }),
    Ozone("O₃", R.string.pollutant_ozone, 100.0, { it.o3 }),
    NitrogenDioxide("NO₂", R.string.pollutant_nitrogen_dioxide, 25.0, { it.no2 }),
    SulfurDioxide("SO₂", R.string.pollutant_sulfur_dioxide, 40.0, { it.so2 }),
    CarbonMonoxide("CO", R.string.pollutant_carbon_monoxide, 4000.0, { it.co }),
}

/** A pollutant with its current reading. */
data class PollutantReading(val pollutant: Pollutant, val amount: Double) {
    /** 1 means exactly at the guideline. */
    val share: Float = (amount / pollutant.guideline).toFloat()

    /** Length of the bar. The guideline sits in the middle, twice the guideline or more fills it. */
    val barFraction: Float = (share / 2f).coerceIn(0.02f, 1f)

    val color: Color = when {
        share <= 1f -> AirQualityLevel.Good.color
        share <= 2f -> AirQualityLevel.Sensitive.color
        else -> AirQualityLevel.Unhealthy.color
    }

    val text: String = "${if (amount in 0.05..9.95) "%.1f".format(amount) else amount.roundToInt().toString()} µg/m³"
}

/** Every pollutant with a reading, the one furthest above its guideline first. */
fun AirQuality.readings(): List<PollutantReading> = Pollutant.entries
    .map { PollutantReading(it, it.amount(this)) }
    .filter { it.amount > 0.0 }
    .sortedByDescending { it.share }
