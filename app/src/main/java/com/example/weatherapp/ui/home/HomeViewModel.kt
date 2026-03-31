package com.example.weatherapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        fetchWeather(
            lat = DEFAULT_MOSCOW_LAT,
            lon = DEFAULT_MOSCOW_LON,
            city = DEFAULT_CITY
        )
    }

    fun fetchWeather(lat: Double, lon: Double, city: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    offlineWarning = null,
                    cityName = city,
                    latitude = lat,
                    longitude = lon
                )
            }
            runCatching { repository.getWeather(lat, lon, city) }
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            weather = result.weather,
                            isLoading = false,
                            error = null,
                            cityName = result.cityName,
                            latitude = result.latitude,
                            longitude = result.longitude,
                            offlineWarning = if (result.isOffline) {
                                "Данные могут быть неактуальны (оффлайн режим)"
                            } else {
                                null
                            }
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message ?: "Не удалось загрузить погоду",
                            cityName = city,
                            latitude = lat,
                            longitude = lon,
                            offlineWarning = null
                        )
                    }
                }
        }
    }

    fun consumeOfflineWarning() {
        _uiState.update { it.copy(offlineWarning = null) }
    }

    private companion object {
        private const val DEFAULT_CITY = "Москва"
        private const val DEFAULT_MOSCOW_LAT = 55.75
        private const val DEFAULT_MOSCOW_LON = 37.61
    }
}
