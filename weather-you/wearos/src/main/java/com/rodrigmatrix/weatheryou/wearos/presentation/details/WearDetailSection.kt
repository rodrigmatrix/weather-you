package com.rodrigmatrix.weatheryou.wearos.presentation.details

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Masks
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.ui.graphics.vector.ImageVector
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.wearos.R

/** Pages that open from the cards on the watch home screen. */
enum class WearDetailSection(@StringRes val title: Int, val icon: ImageVector) {
    Alerts(DomainR.string.weather_alerts, Icons.Rounded.WarningAmber),
    Hourly(R.string.watch_hourly, Icons.Rounded.Schedule),
    Daily(DomainR.string.daily_forecast, Icons.Rounded.CalendarMonth),
    Precipitation(DomainR.string.precipitation, Icons.Rounded.Umbrella),
    Wind(DomainR.string.wind, Icons.Rounded.Air),
    Humidity(DomainR.string.humidity, Icons.Rounded.WaterDrop),
    FeelsLike(DomainR.string.feels_like, Icons.Rounded.Thermostat),
    UvIndex(DomainR.string.uv_index, Icons.Rounded.WbSunny),
    CloudCover(DomainR.string.cloud_cover, Icons.Rounded.Cloud),
    Visibility(DomainR.string.visibility, Icons.Rounded.Visibility),
    Sun(DomainR.string.sunrise_sunset, Icons.Rounded.WbTwilight),
    AirQuality(DomainR.string.air_quality, Icons.Rounded.Masks),
    Pressure(DomainR.string.pressure, Icons.Rounded.Speed),
    Moon(DomainR.string.moon, Icons.Rounded.NightsStay),
}
