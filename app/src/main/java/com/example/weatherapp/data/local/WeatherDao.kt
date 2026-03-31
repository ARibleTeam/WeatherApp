package com.example.weatherapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface WeatherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WeatherEntity)

    @Query("SELECT * FROM weather_cache WHERE id = 1")
    suspend fun getLatest(): WeatherEntity?

    @Query("SELECT * FROM weather_cache WHERE id = 1")
    fun getLatestSync(): WeatherEntity?
}
