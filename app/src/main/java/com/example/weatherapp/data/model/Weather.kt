package com.example.weatherapp.data.model

data class Weather(
    val currentTemperature: Double,
    val description: String,
    val condition: WeatherCondition,
    val forecast: List<ForecastDay>
)

data class ForecastDay(
    val date: String,
    val minTemperature: Double,
    val maxTemperature: Double,
    val condition: WeatherCondition,
    val description: String
)

enum class WeatherCondition {
    SUNNY,
    CLOUDY,
    RAINY,
    NIGHT
}
