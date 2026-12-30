package com.rodrigmatrix.weatheryou.data.analytics

import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WeatherCard
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AnalyticsValuesTest {

    @Test
    fun `values become types Firebase keeps`() {
        assertEquals("true", true.toParamValue())
        assertEquals(3L, 3.toParamValue())
        assertEquals(1.5, 1.5.toParamValue())
        assertEquals("uv_index", WeatherCard.UvIndex.toParamValue())
        assertEquals("dark_fern", AppColorPreference.DARK_FERN.toParamValue())
        assertEquals(100, "x".repeat(300).toParamValue().toString().length)
    }

    @Test
    fun `error reasons never repeat the message`() {
        assertEquals("offline", UnknownHostException("weatherkit.apple.com").analyticsReason())
        assertEquals("timeout", RuntimeException(SocketTimeoutException("-3.71,-38.54")).analyticsReason())
        assertEquals("network", IOException("Fortaleza").analyticsReason())
        assertEquals("other", IllegalStateException("Fortaleza").analyticsReason())
    }

    @Test
    fun `only changed settings are reported`() {
        val old = AppSettings.DEFAULT
        assertEquals(emptyList<Pair<String, Any>>(), settingChanges(old, old))
        assertEquals(
            listOf(
                "temperature_unit" to TemperaturePreference.IMPERIAL,
                "sky_mode" to true,
                "card_order" to "changed",
            ),
            settingChanges(
                old,
                old.copy(
                    temperaturePreference = TemperaturePreference.IMPERIAL,
                    enableWeatherAnimations = true,
                    weatherCardList = old.weatherCardList.reversed(),
                ),
            ),
        )
    }
}
