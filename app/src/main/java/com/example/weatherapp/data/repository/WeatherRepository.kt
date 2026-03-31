package com.example.weatherapp.data.repository

interface WeatherRepository {
    suspend fun getWeather(lat: Double, lon: Double, cityName: String): WeatherLoadResult
}
