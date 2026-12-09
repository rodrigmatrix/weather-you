package com.rodrigmatrix.weatheryou.data.repository

import app.cash.turbine.test
import com.google.firebase.analytics.FirebaseAnalytics
import com.rodrigmatrix.weatheryou.data.local.UserLocationDataSource
import com.rodrigmatrix.weatheryou.data.local.WeatherLocalDataSource
import com.rodrigmatrix.weatheryou.data.local.model.CurrentLocationEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherLocationEntity
import com.rodrigmatrix.weatheryou.data.remote.WeatherYouRemoteDataSource
import com.rodrigmatrix.weatheryou.domain.model.PrecipitationType
import com.rodrigmatrix.weatheryou.domain.model.PressureTrend
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.repository.SearchRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.joda.time.DateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class WeatherRepositoryImplTest {

    @Test
    fun `getLocationsList emits saved cities even when current location has no cached weather`() = runTest {
        val localDataSource = mockk<WeatherLocalDataSource>()
        val savedEntity = locationEntity(id = 1, name = "Sao Paulo", lat = -23.55, lon = -46.63)
        val currentLocationEntity = CurrentLocationEntity(
            name = "Current City",
            latitude = -23.50,
            longitude = -46.60,
            countryCode = "BR",
            timeZone = "America/Sao_Paulo",
            lastUpdate = DateTime.now().toString("yyyy-MM-dd HH:mm:ss"),
        )

        every { localDataSource.getAllLocations() } returns flowOf(listOf(savedEntity))
        every { localDataSource.getCurrentLocation() } returns flowOf(currentLocationEntity)
        every { localDataSource.getCurrentLocationWeather() } returns flowOf(null)
        every { localDataSource.getWeather(-23.55, -46.63) } returns flowOf(
            weatherEntity(name = "Sao Paulo", lat = -23.55, lon = -46.63)
        )

        val repository = createRepository(localDataSource = localDataSource)

        repository.getLocationsList().test {
            val locations = awaitItem()
            assertEquals(1, locations.size)
            assertEquals("Sao Paulo", locations.first().name)
            awaitComplete()
        }
    }

    @Test
    fun `getLocationsList emits remaining saved cities when one saved city has no cached weather`() = runTest {
        val localDataSource = mockk<WeatherLocalDataSource>()
        val first = locationEntity(id = 1, name = "Sao Paulo", lat = -23.55, lon = -46.63)
        val second = locationEntity(id = 2, name = "New York", lat = 40.71, lon = -74.00)

        every { localDataSource.getAllLocations() } returns flowOf(listOf(first, second))
        every { localDataSource.getCurrentLocation() } returns flowOf(null)
        every { localDataSource.getWeather(-23.55, -46.63) } returns flowOf(null)
        every { localDataSource.getWeather(40.71, -74.00) } returns flowOf(
            weatherEntity(name = "New York", lat = 40.71, lon = -74.00)
        )

        val repository = createRepository(localDataSource = localDataSource)

        repository.getLocationsList().test {
            val locations = awaitItem()
            assertEquals(listOf("New York"), locations.map { it.name })
            awaitComplete()
        }
    }

    @Test
    fun `getLocationsList updates reactively when missing current location weather arrives later`() = runTest {
        val localDataSource = mockk<WeatherLocalDataSource>()
        val savedEntity = locationEntity(id = 1, name = "Sao Paulo", lat = -23.55, lon = -46.63)
        val currentLocationEntity = CurrentLocationEntity(
            name = "Current City",
            latitude = -23.50,
            longitude = -46.60,
            countryCode = "BR",
            timeZone = "America/Sao_Paulo",
            lastUpdate = DateTime.now().toString("yyyy-MM-dd HH:mm:ss"),
        )
        val currentWeatherFlow = MutableStateFlow<WeatherEntity?>(null)

        every { localDataSource.getAllLocations() } returns flowOf(listOf(savedEntity))
        every { localDataSource.getCurrentLocation() } returns flowOf(currentLocationEntity)
        every { localDataSource.getCurrentLocationWeather() } returns currentWeatherFlow
        every { localDataSource.getWeather(-23.55, -46.63) } returns flowOf(
            weatherEntity(name = "Sao Paulo", lat = -23.55, lon = -46.63)
        )

        val repository = createRepository(localDataSource = localDataSource)

        repository.getLocationsList().test {
            assertEquals(listOf("Sao Paulo"), awaitItem().map { it.name })

            currentWeatherFlow.value = weatherEntity(
                name = "Current City",
                lat = -23.50,
                lon = -46.60,
                isCurrentLocation = true,
            )

            val updated = awaitItem()
            assertEquals(setOf("Sao Paulo", "Current City"), updated.map { it.name }.toSet())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getLocationsList does not resubscribe inner flows when currentLocation lastUpdate changes`() = runTest {
        val localDataSource = mockk<WeatherLocalDataSource>()
        val savedEntity = locationEntity(id = 1, name = "Sao Paulo", lat = -23.55, lon = -46.63)
        val initialCurrent = CurrentLocationEntity(
            name = "Current City",
            latitude = -23.50,
            longitude = -46.60,
            countryCode = "BR",
            timeZone = "America/Sao_Paulo",
            lastUpdate = "2026-12-09 09:00:00",
        )
        val currentLocationFlow = MutableStateFlow<CurrentLocationEntity?>(initialCurrent)
        val savedWeather = weatherEntity(name = "Sao Paulo", lat = -23.55, lon = -46.63)
        val currentWeather = weatherEntity(
            name = "Current City",
            lat = -23.50,
            lon = -46.60,
            isCurrentLocation = true,
        )

        every { localDataSource.getAllLocations() } returns MutableStateFlow(listOf(savedEntity))
        every { localDataSource.getCurrentLocation() } returns currentLocationFlow
        every { localDataSource.getCurrentLocationWeather() } returns MutableStateFlow(currentWeather)
        every { localDataSource.getWeather(-23.55, -46.63) } returns MutableStateFlow(savedWeather)

        val repository = createRepository(localDataSource = localDataSource)

        repository.getLocationsList().test {
            assertEquals(2, awaitItem().size)

            currentLocationFlow.value = initialCurrent.copy(lastUpdate = "2026-12-09 09:05:00")
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }

        verify(exactly = 1) { localDataSource.getWeather(-23.55, -46.63) }
        verify(exactly = 1) { localDataSource.getCurrentLocationWeather() }
    }

    @Test
    fun `addLocation fails and does not persist location when WeatherKit request fails`() = runTest {
        val localDataSource = mockk<WeatherLocalDataSource>(relaxed = true)
        val remoteDataSource = mockk<WeatherYouRemoteDataSource>()
        val searchRepository = mockk<SearchRepository>()

        every { localDataSource.getLocation(40.71, -74.00) } returns flowOf(null)
        every { localDataSource.getWeather(40.71, -74.00) } returns flowOf(null)
        every { searchRepository.getTimezone(40.71, -74.00) } returns flowOf("America/New_York")
        every { remoteDataSource.getWeather(40.71, -74.00, "US", "America/New_York") } returns flow {
            throw IOException("401 Unauthorized")
        }

        val repository = createRepository(
            remoteDataSource = remoteDataSource,
            localDataSource = localDataSource,
            searchRepository = searchRepository,
        )

        try {
            repository.addLocation("New York", 40.71, -74.00, "us").first()
            fail("Expected IOException")
        } catch (expected: IOException) {
            assertTrue(expected.message.orEmpty().contains("Weather is not available"))
        }

        verify(exactly = 0) { localDataSource.upsertLocation(any()) }
        verify(exactly = 0) { localDataSource.upsertWeather(any()) }
    }

    @Test
    fun `addLocation fails and does not call WeatherKit when timezone lookup is blank`() = runTest {
        val localDataSource = mockk<WeatherLocalDataSource>(relaxed = true)
        val remoteDataSource = mockk<WeatherYouRemoteDataSource>(relaxed = true)
        val searchRepository = mockk<SearchRepository>()

        every { localDataSource.getLocation(40.71, -74.00) } returns flowOf(null)
        every { searchRepository.getTimezone(40.71, -74.00) } returns flowOf("")

        val repository = createRepository(
            remoteDataSource = remoteDataSource,
            localDataSource = localDataSource,
            searchRepository = searchRepository,
        )

        try {
            repository.addLocation("New York", 40.71, -74.00, "us").first()
            fail("Expected IllegalStateException")
        } catch (expected: IllegalStateException) {
            assertTrue(expected.message.orEmpty().contains("time zone"))
        }

        verify(exactly = 0) { remoteDataSource.getWeather(any<Double>(), any<Double>(), any(), any()) }
        verify(exactly = 0) { localDataSource.upsertLocation(any()) }
    }

    @Test
    fun `fetchLocationsList does not overwrite cached weather when remote refresh fails and still refreshes other cities`() = runTest {
        val localDataSource = mockk<WeatherLocalDataSource>()
        val remoteDataSource = mockk<WeatherYouRemoteDataSource>()
        val first = locationEntity(id = 1, name = "Sao Paulo", lat = -23.55, lon = -46.63)
        val second = locationEntity(id = 2, name = "London", lat = 51.50, lon = -0.12, countryCode = "GB", timeZone = "Europe/London")
        val expired = DateTime.now().minusHours(2).toString("yyyy-MM-dd HH:mm:ss")

        every { localDataSource.getAllLocations() } returns flowOf(listOf(first, second))
        every { localDataSource.getCurrentLocation() } returns flowOf(null)
        every { localDataSource.getWeather(-23.55, -46.63) } returns flowOf(
            weatherEntity(name = "Sao Paulo", lat = -23.55, lon = -46.63, expirationDate = expired)
        )
        every { localDataSource.getWeather(51.50, -0.12) } returns flowOf(
            weatherEntity(name = "London", lat = 51.50, lon = -0.12, timeZone = "Europe/London", expirationDate = expired)
        )
        every { localDataSource.upsertWeather(any()) } returns flowOf(Unit)

        every { remoteDataSource.getWeather(-23.55, -46.63, "BR", "America/Sao_Paulo") } returns flow {
            throw IOException("HTTP 503")
        }
        every { remoteDataSource.getWeather(51.50, -0.12, "GB", "Europe/London") } returns flowOf(
            domainWeather(name = "London", lat = 51.50, lon = -0.12, timeZone = "Europe/London")
        )

        val repository = createRepository(
            remoteDataSource = remoteDataSource,
            localDataSource = localDataSource,
        )

        repository.fetchLocationsList(forceUpdate = true).first()

        // Failed Sao Paulo must NOT rewrite Room; succeeded London writes exactly once.
        verify(exactly = 0) {
            localDataSource.upsertWeather(match { it.latitude == -23.55 && it.longitude == -46.63 })
        }
        verify(exactly = 1) {
            localDataSource.upsertWeather(match { it.latitude == 51.50 && it.longitude == -0.12 })
        }
    }

    @Test
    fun `fetchLocationsList rethrows CancellationException instead of retrying`() = runTest {
        val localDataSource = mockk<WeatherLocalDataSource>()
        every { localDataSource.getAllLocations() } returns flowOf(emptyList())
        every { localDataSource.getCurrentLocation() } returns flow {
            throw CancellationException("cancelled")
        }

        val repository = createRepository(localDataSource = localDataSource)

        try {
            repository.fetchLocationsList(forceUpdate = true).first()
            fail("Expected CancellationException")
        } catch (_: CancellationException) {
            // Expected
        }
    }

    private fun createRepository(
        remoteDataSource: WeatherYouRemoteDataSource = mockk(relaxed = true),
        localDataSource: WeatherLocalDataSource = mockk(relaxed = true),
        userLocationDataSource: UserLocationDataSource = mockk(relaxed = true),
        searchRepository: SearchRepository = mockk(relaxed = true),
    ) = WeatherRepositoryImpl(
        weatherYouRemoteDataSource = remoteDataSource,
        weatherLocalDataSource = localDataSource,
        userLocationDataSource = userLocationDataSource,
        searchRepository = searchRepository,
        applicationContext = mockk(relaxed = true),
        firebaseAnalytics = mockk<FirebaseAnalytics>(relaxed = true),
    )

    private fun locationEntity(
        id: Int,
        name: String,
        lat: Double,
        lon: Double,
        countryCode: String = "BR",
        timeZone: String = "America/Sao_Paulo",
    ) = WeatherLocationEntity(
        id = id,
        latitude = lat,
        longitude = lon,
        orderIndex = id - 1,
        name = name,
        countryCode = countryCode,
        timeZone = timeZone,
    )

    private fun weatherEntity(
        name: String,
        lat: Double,
        lon: Double,
        isCurrentLocation: Boolean = false,
        timeZone: String = "America/Sao_Paulo",
        expirationDate: String = DateTime.now().plusHours(1).toString("yyyy-MM-dd HH:mm:ss"),
    ) = WeatherEntity(
        name = name,
        latitude = lat,
        longitude = lon,
        isCurrentLocation = isCurrentLocation,
        currentWeather = 22.0,
        currentCondition = "Clear",
        maxTemperature = 26.0,
        lowestTemperature = 17.0,
        feelsLike = 22.0,
        currentTime = DateTime.now().toString("yyyy-MM-dd HH:mm:ss"),
        isDaylight = true,
        expirationDate = expirationDate,
        timeZone = timeZone,
        precipitationProbability = 0.0,
        precipitationType = "Clear",
        humidity = 50.0,
        dewPoint = 11.0,
        windSpeed = 5.0,
        windDirection = 180.0,
        uvIndex = 2.0,
        sunrise = DateTime.now().toString("yyyy-MM-dd HH:mm:ss"),
        sunset = DateTime.now().toString("yyyy-MM-dd HH:mm:ss"),
        visibility = 10.0,
        pressure = 1015.0,
        countryCode = "BR",
        minWeekTemperature = 15.0,
        maxWeekTemperature = 28.0,
        cloudCover = 10.0,
        pressureTrend = "Steady",
        windGust = 7.0,
        days = emptyList(),
        hours = emptyList(),
    )

    private fun domainWeather(
        name: String,
        lat: Double,
        lon: Double,
        timeZone: String = "America/Sao_Paulo",
    ) = WeatherLocation(
        id = 0,
        name = name,
        latitude = lat,
        longitude = lon,
        isCurrentLocation = false,
        currentWeather = 18.0,
        currentCondition = WeatherCondition.Clear,
        maxTemperature = 22.0,
        lowestTemperature = 12.0,
        feelsLike = 18.0,
        currentTime = DateTime.now(),
        expirationDate = DateTime.now().plusHours(1),
        cloudCover = 0.0,
        timeZone = timeZone,
        precipitationProbability = 0.0,
        precipitationType = PrecipitationType.Clear,
        humidity = 50.0,
        dewPoint = 10.0,
        windSpeed = 5.0,
        windDirection = 180.0,
        windGust = 7.0,
        uvIndex = 1.0,
        sunrise = DateTime.now(),
        sunset = DateTime.now(),
        visibility = 10.0,
        pressure = 1013.0,
        pressureTrend = PressureTrend.Steady,
        countryCode = "GB",
        minWeekTemperature = 10.0,
        maxWeekTemperature = 25.0,
    )
}
