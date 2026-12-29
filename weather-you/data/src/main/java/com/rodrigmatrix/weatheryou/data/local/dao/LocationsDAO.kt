package com.rodrigmatrix.weatheryou.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rodrigmatrix.weatheryou.data.local.model.CurrentLocationEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherLocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationsDAO {

    @Query("SELECT * FROM locations")
    fun getAllLocations(): Flow<List<WeatherLocationEntity>>

    @Query("SELECT * FROM locations WHERE latitude LIKE :latitude AND longitude LIKE :longitude")
    fun getLocation(latitude: Double, longitude: Double): Flow<WeatherLocationEntity?>

    @Query("SELECT * FROM locations WHERE id LIKE :id")
    fun getLocation(id: Int): Flow<WeatherLocationEntity>

    @Query("SELECT * FROM currentLocation")
    fun getCurrentLocation(): Flow<CurrentLocationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertCurrentLocation(currentLocation: CurrentLocationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocation(weatherLocation: WeatherLocationEntity)

    /** Every copy of the city goes, since they share one forecast and can't be shown without it. */
    @Query("DELETE FROM locations WHERE id = :id OR (latitude = :latitude AND longitude = :longitude)")
    fun deleteLocation(id: Int, latitude: Double, longitude: Double)
}