package com.rodrigmatrix.weatheryou.data.repository

import com.rodrigmatrix.weatheryou.data.local.WeatherLocalDataSource
import com.rodrigmatrix.weatheryou.data.local.model.WeatherAlertEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherLocationEntity
import com.rodrigmatrix.weatheryou.data.mapper.toEntityString
import com.rodrigmatrix.weatheryou.data.remote.WeatherYouRemoteDataSource
import com.rodrigmatrix.weatheryou.data.remote.inmet.InmetAlertsDataSource
import com.rodrigmatrix.weatheryou.data.remote.weatherapi.WeatherApiEnrichmentDataSource
import com.rodrigmatrix.weatheryou.data.remote.weatherapi.WeatherEnrichmentResult
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class FetchAlertsTest {

    private fun city(id: Int, country: String) = WeatherLocationEntity(
        id = id,
        latitude = id.toDouble(),
        orderIndex = id,
        longitude = id.toDouble(),
        name = "City $id",
        countryCode = country,
        timeZone = "UTC",
    )

    private val remote = mockk<WeatherYouRemoteDataSource>()
    private val enrichment = mockk<WeatherApiEnrichmentDataSource> {
        every { isEnabled() } returns false
        every { cacheTtlMillis() } returns 1_000L
    }
    private val inmet = mockk<InmetAlertsDataSource> {
        every { isBrazilLocation(any(), any(), any()) } answers { firstArg<String>() == "BR" }
    }

    private fun savedWeather(minutesAgo: Int, vararg alerts: WeatherAlertEntity) = WeatherEntity(
        name = "City 1", latitude = 1.0, longitude = 1.0, isCurrentLocation = false, currentWeather = 0.0,
        currentCondition = "Clear", maxTemperature = 0.0, lowestTemperature = 0.0, feelsLike = 0.0,
        currentTime = DateTime.now(DateTimeZone.UTC).minusMinutes(minutesAgo).toEntityString(), isDaylight = true,
        expirationDate = DateTime.now(DateTimeZone.UTC).toEntityString(), timeZone = "UTC", precipitationProbability = 0.0,
        precipitationType = "Clear", humidity = 0.0, dewPoint = 0.0, windSpeed = 0.0, windDirection = 0.0,
        uvIndex = 0.0, sunrise = DateTime.now(DateTimeZone.UTC).toEntityString(), sunset = DateTime.now(DateTimeZone.UTC).toEntityString(),
        visibility = 0.0, pressure = 0.0, countryCode = "US", minWeekTemperature = 0.0,
        maxWeekTemperature = 0.0, cloudCover = 0.0, pressureTrend = "Rising", windGust = 0.0,
        days = emptyList(), hours = emptyList(), alerts = alerts.toList(),
    )

    private var saved: WeatherEntity? = null

    private fun repository(vararg cities: WeatherLocationEntity) = WeatherRepositoryImpl(
        weatherYouRemoteDataSource = remote,
        weatherLocalDataSource = mockk<WeatherLocalDataSource> {
            every { getAllLocations() } returns flowOf(cities.toList())
            every { getCurrentLocation() } returns flowOf(null)
            every { getWeather(any(), any()) } answers { flowOf(saved) }
            every { updateEnrichment(any()) } returns flowOf(Unit)
        },
        userLocationDataSource = mockk(),
        searchRepository = mockk(),
        applicationContext = mockk(relaxed = true) {
            every { checkPermission(any(), any(), any()) } returns -1
        },
        firebaseAnalytics = mockk(relaxed = true),
        inmetAlertsDataSource = inmet,
        weatherApiEnrichmentDataSource = enrichment,
    )

    @Test
    fun `asks the fallback when Apple Weather has no alerts`() = runBlocking {
        val flood = WeatherAlert(id = "flood", description = "Flood Watch")
        coEvery { remote.getAlerts(any(), any(), any(), any()) } returns emptyList()
        every { enrichment.isEnabled() } returns true
        coEvery { enrichment.fetchEnrichment(any(), any(), any()) } returns
            WeatherEnrichmentResult(listOf(flood), airQuality = null, fetchedAtMillis = 1L)
        val places = repository(city(1, "US")).fetchAlerts(onlyCurrentLocation = false).first()
        assertEquals(listOf(flood), places.single().alerts)
    }

    @Test
    fun `asks the fallback when Apple Weather fails`() = runBlocking {
        val flood = WeatherAlert(id = "flood", description = "Flood Watch")
        coEvery { remote.getAlerts(any(), any(), any(), any()) } throws IOException()
        every { enrichment.isEnabled() } returns true
        coEvery { enrichment.fetchEnrichment(any(), any(), any()) } returns
            WeatherEnrichmentResult(listOf(flood), airQuality = null, fetchedAtMillis = 1L)
        val places = repository(city(1, "US")).fetchAlerts(onlyCurrentLocation = false).first()
        assertEquals(listOf(flood), places.single().alerts)
    }

    @Test(expected = IOException::class)
    fun `no alerts from the fallback do not hide that Apple Weather failed`() {
        runBlocking {
            coEvery { remote.getAlerts(any(), any(), any(), any()) } throws IOException()
            every { enrichment.isEnabled() } returns true
            coEvery { enrichment.fetchEnrichment(any(), any(), any()) } returns
                WeatherEnrichmentResult(emptyList(), airQuality = null, fetchedAtMillis = 1L)
            repository(city(1, "US")).fetchAlerts(onlyCurrentLocation = false).first()
        }
    }

    @Test
    fun `new saved alerts of Apple Weather are used without asking anyone`() = runBlocking {
        saved = savedWeather(minutesAgo = 5, WeatherAlertEntity(id = "apple", description = "Storm", countryCode = "US"))
        every { enrichment.isEnabled() } returns true
        val places = repository(city(1, "US")).fetchAlerts(onlyCurrentLocation = false).first()
        assertEquals(listOf("apple"), places.single().alerts?.map { it.id })
        coVerify(exactly = 0) { enrichment.fetchEnrichment(any(), any(), any()) }
    }

    @Test
    fun `saved alerts that Apple Weather withdrew are left out`() = runBlocking {
        saved = savedWeather(
            minutesAgo = 90,
            WeatherAlertEntity(id = "apple", description = "Storm", countryCode = "US"),
            WeatherAlertEntity(id = "other", description = "Flood Watch"),
        )
        coEvery { remote.getAlerts(any(), any(), any(), any()) } returns emptyList()
        val places = repository(city(1, "US")).fetchAlerts(onlyCurrentLocation = false).first()
        assertEquals(listOf("other"), places.single().alerts?.map { it.id })
    }

    @Test
    fun `Brazilian cities only ask INMET`() = runBlocking {
        val storm = WeatherAlert(id = "inmet_1", description = "Storm")
        coEvery { inmet.getAlertsForLocation(any(), any(), any(), failOnError = true) } returns listOf(storm)
        val places = repository(city(1, "BR")).fetchAlerts(onlyCurrentLocation = false).first()
        assertEquals(listOf(storm), places.single().alerts)
        coVerify(exactly = 0) { remote.getAlerts(any(), any(), any(), any()) }
    }

    @Test
    fun `a city that fails has no answer`() = runBlocking {
        coEvery { remote.getAlerts(1.0, any(), any(), any()) } throws IOException()
        coEvery { remote.getAlerts(2.0, any(), any(), any()) } returns emptyList()
        val places = repository(city(1, "US"), city(2, "US")).fetchAlerts(onlyCurrentLocation = false).first()
        assertEquals(listOf(null, emptyList<WeatherAlert>()), places.map { it.alerts })
    }

    @Test(expected = IOException::class)
    fun `fails when no city could be checked`() {
        runBlocking {
            coEvery { remote.getAlerts(any(), any(), any(), any()) } throws IOException()
            repository(city(1, "US")).fetchAlerts(onlyCurrentLocation = false).first()
        }
    }

    @Test
    fun `cities are skipped when only the current location counts`() = runBlocking {
        assertTrue(repository(city(1, "US")).fetchAlerts(onlyCurrentLocation = true).first().isEmpty())
    }
}
