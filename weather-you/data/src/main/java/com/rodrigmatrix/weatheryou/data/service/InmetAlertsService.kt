package com.rodrigmatrix.weatheryou.data.service

import com.rodrigmatrix.weatheryou.data.model.inmet.InmetAlertsResponse
import retrofit2.http.GET

interface InmetAlertsService {

    @GET("avisos/ativos")
    suspend fun getActiveAlerts(): InmetAlertsResponse
}
