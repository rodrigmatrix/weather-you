package com.rodrigmatrix.weatheryou.data.local

import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.rodrigmatrix.weatheryou.data.exception.CurrentLocationNotFoundException
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class UserLocationDataSourceImplTest {

    @Test
    fun `Address toCurrentLocation skips null components and never throws on null countryCode`() {
        val address = mockk<Address> {
            every { subAdminArea } returns null
            every { adminArea } returns "Sao Paulo"
            every { countryName } returns "Brazil"
            every { locality } returns "Sao Paulo"
            every { latitude } returns -23.55
            every { longitude } returns -46.63
            every { countryCode } returns null
        }

        val dataSource = UserLocationDataSourceImpl(
            locationServices = mockk(relaxed = true),
            locationManager = mockk(relaxed = true),
            geoCoder = mockk(relaxed = true),
        )

        val current = with(dataSource) { address.toCurrentLocation() }

        assertEquals("Sao Paulo,Brazil", current.name)
        assertFalse(current.name.contains("null"))
        assertEquals("", current.countryCode)
    }

    @Test
    fun `getCurrentLocation throws CurrentLocationNotFoundException when Geocoder fails with IOException`() = runTest {
        val location = mockk<Location> {
            every { latitude } returns -23.55
            every { longitude } returns -46.63
        }
        val locationManager = mockk<LocationManager>()
        every { locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER) } returns location

        val geocoder = mockk<Geocoder>()
        @Suppress("DEPRECATION")
        every { geocoder.getFromLocation(-23.55, -46.63, 1) } throws IOException("Service unavailable")

        val dataSource = UserLocationDataSourceImpl(
            locationServices = mockk(relaxed = true),
            locationManager = locationManager,
            geoCoder = geocoder,
        )

        try {
            dataSource.getCurrentLocation().first()
            fail("Expected CurrentLocationNotFoundException")
        } catch (_: CurrentLocationNotFoundException) {
            // Expected
        }
    }
}
