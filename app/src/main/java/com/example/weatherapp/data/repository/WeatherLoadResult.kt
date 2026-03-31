package com.example.weatherapp.data.repository

import com.example.weatherapp.data.model.Weather

data class WeatherLoadResult(
    val weather: Weather,
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val isOffline: Boolean
)
