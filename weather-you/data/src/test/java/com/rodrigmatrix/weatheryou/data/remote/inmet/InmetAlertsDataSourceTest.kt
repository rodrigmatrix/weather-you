package com.rodrigmatrix.weatheryou.data.remote.inmet

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.rodrigmatrix.weatheryou.data.service.InmetAlertsService
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit

class InmetAlertsDataSourceTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun `point in polygon matches interior and excludes hole and exterior`() {
        val service = Retrofit.Builder()
            .baseUrl(InmetAlertsDataSource.BASE_URL)
            .client(OkHttpClient())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(InmetAlertsService::class.java)
        val dataSource = InmetAlertsDataSource(service, json) { "" }

        val outer = listOf(
            -47.0 to -24.0,
            -46.0 to -24.0,
            -46.0 to -23.0,
            -47.0 to -23.0,
            -47.0 to -24.0,
        )
        val hole = listOf(
            -46.6 to -23.6,
            -46.4 to -23.6,
            -46.4 to -23.4,
            -46.6 to -23.4,
            -46.6 to -23.6,
        )
        assertTrue(dataSource.containsPoint(listOf(outer), -46.6333, -23.5505))
        assertFalse(dataSource.containsPoint(listOf(outer), -74.0060, 40.7128))
        assertFalse(dataSource.containsPoint(listOf(outer, hole), -46.5, -23.5))
        assertTrue(dataSource.containsPoint(listOf(outer, hole), -46.8, -23.5))
    }

    @Test
    fun `live INMET feed returns active alerts for Sao Paulo and none for NYC`() = runBlocking {
        val service = Retrofit.Builder()
            .baseUrl(InmetAlertsDataSource.BASE_URL)
            .client(OkHttpClient())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(InmetAlertsService::class.java)
        val dataSource = InmetAlertsDataSource(service, json) { "" }

        assertTrue(dataSource.isBrazilLocation("BR", -23.5505, -46.6333))
        assertTrue(dataSource.isBrazilLocation("", -23.5505, -46.6333))
        assertFalse(dataSource.isBrazilLocation("US", 40.7128, -74.0060))

        val spAlerts = dataSource.getAlertsForLocation(
            latitude = -23.5505,
            longitude = -46.6333,
            timezone = "America/Sao_Paulo",
        )
        println("INMET Sao Paulo alerts (${spAlerts.size}):")
        spAlerts.forEach { a ->
            println(" - [${a.severity}] ${a.description} | ${a.effectiveTime} -> ${a.expireTime} | ${a.source}")
        }
        assertTrue("Expected active INMET alerts for Sao Paulo", spAlerts.isNotEmpty())

        val nycAlerts = dataSource.getAlertsForLocation(
            latitude = 40.7128,
            longitude = -74.0060,
            timezone = "America/New_York",
        )
        assertTrue("Expected 0 INMET alerts for NYC", nycAlerts.isEmpty())
    }
}
