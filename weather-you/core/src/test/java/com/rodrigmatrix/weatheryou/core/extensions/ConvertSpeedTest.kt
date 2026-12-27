package com.rodrigmatrix.weatheryou.core.extensions

import com.rodrigmatrix.weatheryou.domain.model.WindUnitPreference
import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertSpeedTest {

    @Test
    fun `converts kilometres per hour to every unit`() {
        assertEquals("36", 36.0.convertSpeed(WindUnitPreference.KPH))
        assertEquals("22", 36.0.convertSpeed(WindUnitPreference.MPH))
        assertEquals("10", 36.0.convertSpeed(WindUnitPreference.MS))
        assertEquals("19", 36.0.convertSpeed(WindUnitPreference.KN))
    }
}