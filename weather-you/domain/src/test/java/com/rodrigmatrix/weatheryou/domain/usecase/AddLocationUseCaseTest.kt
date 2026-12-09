package com.rodrigmatrix.weatheryou.domain.usecase

import com.rodrigmatrix.weatheryou.domain.exception.LocationLimitException
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import com.rodrigmatrix.weatheryou.domain.repository.WeatherRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class AddLocationUseCaseTest {

    @Test
    fun `throws LocationLimitException when free user reaches remote config limit`() = runTest {
        val weatherRepository = mockk<WeatherRepository>(relaxed = true)
        val remoteConfig = mockk<GetRemoteConfigLongUseCase>()
        val settingsRepository = mockk<SettingsRepository>()

        every { weatherRepository.getLocationsSize() } returns flowOf(4)
        every { remoteConfig("locations_limit") } returns 4L
        every { settingsRepository.getIsPremiumUser() } returns flowOf(false)

        val useCase = AddLocationUseCase(weatherRepository, remoteConfig, settingsRepository)

        try {
            useCase("Paris", 48.85, 2.35, "FR").first()
            fail("Expected LocationLimitException")
        } catch (expected: LocationLimitException) {
            assertEquals(4, expected.locationLimit)
        }
        verify(exactly = 0) { weatherRepository.addLocation(any(), any(), any(), any()) }
    }

    @Test
    fun `falls back to default limit 4 when remote config returns 0 or throws`() = runTest {
        val weatherRepository = mockk<WeatherRepository>()
        val remoteConfig = mockk<GetRemoteConfigLongUseCase>()
        val settingsRepository = mockk<SettingsRepository>()

        every { weatherRepository.getLocationsSize() } returns emptyFlow()
        every { remoteConfig("locations_limit") } throws IllegalStateException("Firebase not initialized")
        every { settingsRepository.getIsPremiumUser() } returns flowOf(false)
        every { weatherRepository.addLocation("Paris", 48.85, 2.35, "FR") } returns flowOf(Unit)

        val useCase = AddLocationUseCase(weatherRepository, remoteConfig, settingsRepository)
        useCase("Paris", 48.85, 2.35, "FR").first()

        verify(exactly = 1) { weatherRepository.addLocation("Paris", 48.85, 2.35, "FR") }
    }

    @Test
    fun `allows up to 10 locations for premium user and rejects 11th`() = runTest {
        val weatherRepository = mockk<WeatherRepository>()
        val remoteConfig = mockk<GetRemoteConfigLongUseCase>()
        val settingsRepository = mockk<SettingsRepository>()

        every { remoteConfig("locations_limit") } returns 4L
        every { settingsRepository.getIsPremiumUser() } returns flowOf(true)
        every { weatherRepository.getLocationsSize() } returns flowOf(9)
        every { weatherRepository.addLocation("Paris", 48.85, 2.35, "FR") } returns flowOf(Unit)

        val useCase = AddLocationUseCase(weatherRepository, remoteConfig, settingsRepository)
        useCase("Paris", 48.85, 2.35, "FR").first()

        every { weatherRepository.getLocationsSize() } returns flowOf(10)
        try {
            useCase("Rome", 41.90, 12.49, "IT").first()
            fail("Expected LocationLimitException")
        } catch (expected: LocationLimitException) {
            assertEquals(10, expected.locationLimit)
        }
    }

    @Test
    fun `propagates repository network error`() = runTest {
        val weatherRepository = mockk<WeatherRepository>()
        val remoteConfig = mockk<GetRemoteConfigLongUseCase>()
        val settingsRepository = mockk<SettingsRepository>()

        every { weatherRepository.getLocationsSize() } returns flowOf(0)
        every { remoteConfig("locations_limit") } returns 4L
        every { settingsRepository.getIsPremiumUser() } returns flowOf(false)
        every { weatherRepository.addLocation(any(), any(), any(), any()) } returns flow {
            throw IOException("WeatherKit 401")
        }

        val useCase = AddLocationUseCase(weatherRepository, remoteConfig, settingsRepository)
        try {
            useCase("Paris", 48.85, 2.35, "FR").first()
            fail("Expected IOException")
        } catch (expected: IOException) {
            assertEquals("WeatherKit 401", expected.message)
        }
    }
}
