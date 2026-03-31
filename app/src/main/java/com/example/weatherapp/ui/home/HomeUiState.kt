package com.example.weatherapp.ui.home

import com.example.weatherapp.data.model.Weather

data class HomeUiState(
    val weather: Weather? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val offlineWarning: String? = null,
    val cityName: String = "Москва",
    val latitude: Double = 55.75,
    val longitude: Double = 37.61
)
