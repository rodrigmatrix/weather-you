package com.rodrigmatrix.weatheryou.data.repository

import com.rodrigmatrix.weatheryou.data.local.WeatherLocalDataSource
import com.rodrigmatrix.weatheryou.data.local.model.WeatherLocationEntity
import com.rodrigmatrix.weatheryou.data.remote.WeatherYouRemoteDataSource
import com.rodrigmatrix.weatheryou.domain.repository.SearchRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AddLocationTest {

    private val saved = slot<WeatherLocationEntity>()
    private val tokyo = WeatherLocationEntity(
        id = 7,
        latitude = 35.68,
        orderIndex = 2,
        longitude = 139.69,
        name = "Tokyo",
        countryCode = "JP",
        timeZone = "Asia/Tokyo",
    )
    private val local = mockk<WeatherLocalDataSource> {
        every { getAllLocations() } returns flowOf(listOf(tokyo))
        every { getWeather(any(), any()) } returns flowOf(null)
        every { upsertLocation(capture(saved)) } returns flowOf(Unit)
    }
    private val repository = WeatherRepositoryImpl(
        weatherYouRemoteDataSource = mockk<WeatherYouRemoteDataSource> {
            every { getWeather(any(), any(), any(), any()) } returns emptyFlow()
        },
        weatherLocalDataSource = local,
        userLocationDataSource = mockk(),
        searchRepository = mockk<SearchRepository> {
            every { getTimezone(any(), any()) } returns flowOf("Asia/Tokyo")
        },
        applicationContext = mockk(),
        firebaseAnalytics = mockk(relaxed = true),
    )

    @Test
    fun `adding a saved city again keeps its slot and place`() = runBlocking {
        repository.addLocation("Tokyo", tokyo.latitude, tokyo.longitude, "jp").collect()
        assertEquals(tokyo, saved.captured)
    }

    @Test
    fun `a new city goes to the end in a new slot`() = runBlocking {
        repository.addLocation("Sydney", -33.87, 151.21, "au").collect()
        assertEquals(0, saved.captured.id)
        assertEquals(3, saved.captured.orderIndex)
    }
}
