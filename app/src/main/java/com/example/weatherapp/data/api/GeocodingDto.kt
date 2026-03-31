package com.example.weatherapp.data.api

import com.google.gson.annotations.SerializedName

data class GeocodingResponseDto(
    @SerializedName("results")
    val results: List<CityDto>? = null
)

data class CityDto(
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("latitude")
    val latitude: Double? = null,
    @SerializedName("longitude")
    val longitude: Double? = null,
    @SerializedName("country")
    val country: String? = null
)
