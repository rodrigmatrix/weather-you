package com.rodrigmatrix.weatheryou.data.local.dao

import androidx.room.*
import com.rodrigmatrix.weatheryou.data.local.model.WeatherEnrichmentUpdate
import com.rodrigmatrix.weatheryou.data.local.model.WeatherEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeather(weather: WeatherEntity)

    @Update(entity = WeatherEntity::class)
    suspend fun updateEnrichmentColumns(update: WeatherEnrichmentUpdate)

    @Query("SELECT * FROM weather WHERE latitude = :latitude AND longitude = :longitude")
    suspend fun findWeather(latitude: Double, longitude: Double): WeatherEntity?

    /** Leaves the forecast and official alerts alone, which the app may have refreshed in the meantime. */
    @Transaction
    suspend fun updateEnrichment(update: WeatherEnrichmentUpdate) {
        val current = findWeather(update.latitude, update.longitude) ?: return
        val hasOfficialAlerts = current.alerts.any { !it.isFromWeatherApi }
        updateEnrichmentColumns(if (hasOfficialAlerts) update.copy(alerts = current.alerts) else update)
    }

    @Query("SELECT * FROM weather WHERE latitude LIKE :latitude AND longitude LIKE :longitude")
    fun getLocationWeather(latitude: Double, longitude: Double): Flow<WeatherEntity?>

    @Query("SELECT * FROM weather WHERE isCurrentLocation LIKE 1")
    fun getCurrentLocationWeather(): Flow<WeatherEntity?>

    @Query("DELETE FROM weather WHERE latitude LIKE :latitude AND longitude LIKE :longitude")
    fun deleteWeather(latitude: Double, longitude: Double)
    
    @Query("DELETE FROM weather WHERE isCurrentLocation LIKE 1")
    suspend fun deleteCurrentLocationWeather()

    @Transaction
    suspend fun replaceCurrentLocationWeather(weather: WeatherEntity) {
        deleteCurrentLocationWeather()
        upsertWeather(weather)
    }
}