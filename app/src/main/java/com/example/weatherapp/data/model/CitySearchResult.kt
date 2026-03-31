package com.example.weatherapp.data.model

data class CitySearchResult(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null
)
