package com.example.weatherapp.data.api

import com.google.gson.annotations.SerializedName

data class WeatherDto(
    @SerializedName("current")
    val current: CurrentDto? = null,
    @SerializedName("current_weather")
    val currentWeatherLegacy: CurrentWeatherLegacyDto? = null,
    @SerializedName("daily")
    val daily: DailyDto? = null
)

data class CurrentDto(
    @SerializedName("temperature_2m")
    val temperature: Double? = null,
    @SerializedName("weather_code")
    val weatherCode: Int? = null,
    @SerializedName("is_day")
    val isDay: Int? = null
)

data class CurrentWeatherLegacyDto(
    @SerializedName("temperature")
    val temperature: Double? = null,
    @SerializedName(value = "weathercode", alternate = ["weather_code"])
    val weatherCode: Int? = null,
    @SerializedName("is_day")
    val isDay: Int? = null
)

data class DailyDto(
    @SerializedName("time")
    val dates: List<String>? = null,
    @SerializedName(value = "weather_code", alternate = ["weathercode"])
    val weatherCodes: List<Int>? = null,
    @SerializedName("temperature_2m_max")
    val maxTemperatures: List<Double>? = null,
    @SerializedName("temperature_2m_min")
    val minTemperatures: List<Double>? = null
)
