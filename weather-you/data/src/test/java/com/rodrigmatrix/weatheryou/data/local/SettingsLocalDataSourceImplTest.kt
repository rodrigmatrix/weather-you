package com.rodrigmatrix.weatheryou.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsLocalDataSourceImplTest {

    @Test
    fun `constructor does not block or read DataStore eagerly on caller thread`() {
        val dataStore = mockk<DataStore<Preferences>>(relaxed = true)

        SettingsLocalDataSourceImpl(
            dataStore = dataStore,
            coroutineDispatcher = UnconfinedTestDispatcher(),
        )

        verify(exactly = 0) { dataStore.data }
    }

    @Test
    fun `getAppSettings lazily reads preferences and returns default settings`() = runTest {
        val dataStore = mockk<DataStore<Preferences>>()
        every { dataStore.data } returns flowOf(emptyPreferences())

        val dataSource = SettingsLocalDataSourceImpl(
            dataStore = dataStore,
            coroutineDispatcher = UnconfinedTestDispatcher(testScheduler),
        )

        val settings = dataSource.getAppSettings().first()
        assertNotNull(settings)
    }
}
