package com.rodrigmatrix.weatheryou.data.service

import com.rodrigmatrix.weatheryou.data.model.weatherapi.WeatherApiForecastResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("forecast.json")
    suspend fun getEnrichment(
        @Query("key") apiKey: String,
        @Query("q") query: String,
        @Query("days") days: Int = 1,
        @Query("aqi") aqi: String = "yes",
        @Query("alerts") alerts: String = "yes",
    ): WeatherApiForecastResponse
}
