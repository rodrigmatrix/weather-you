package com.rodrigmatrix.weatheryou.presentation.map

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException
import kotlin.math.exp

class LiveForecastTest {

    @Test
    fun `broken forecast files are reported as a loading problem`() {
        assertThrows(IOException::class.java) { GribDecoder.decode("<html>Not found</html>".encodeToByteArray()) }
        assertThrows(IOException::class.java) { GribDecoder.decode("GRIB".encodeToByteArray() + ByteArray(40)) }
        assertThrows(IOException::class.java) { GribDecoder.decode(ByteArray(0)) }
    }

    @Test
    fun `newest forecast runs come first`() {
        // 27 December 2026, 03:00 UTC
        val runs = ForecastRun.candidates(499_539L)
        assertEquals("20261227 00", "${runs[0].date} ${runs[0].hour}")
        assertEquals("20261226 18", "${runs[1].date} ${runs[1].hour}")
    }

    @Test
    fun `rain motion follows a moving shower`() {
        val (east, south) = RainMotion.between(shower(400, 300), shower(404, 298))
        val index = 300 / RainMotion.STEP * east.columns + 402 / RainMotion.STEP
        val cellsEast = ((east.values[index].toInt() and 0xFF) - 128) / 10f
        val cellsSouth = ((south.values[index].toInt() and 0xFF) - 128) / 10f
        assertEquals(4f, cellsEast, 0.8f)
        assertEquals(-2f, cellsSouth, 0.8f)
    }

    private fun shower(column: Int, row: Int): WeatherGrid {
        val values = ByteArray(1440 * 721) {
            val dx = it % 1440 - column
            val dy = it / 1440 - row
            (200 * exp(-(dx * dx + dy * dy) / 450f)).toInt().toByte()
        }
        return WeatherGrid(1440, 721, values)
    }
}