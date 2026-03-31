package com.example.weatherapp.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.api.WeatherApi
import com.example.weatherapp.data.api.WeatherApiProvider
import com.example.weatherapp.data.model.CitySearchResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private object SearchHistoryStore {
    val items = MutableStateFlow<List<String>>(emptyList())
}

class SearchViewModel(
    private val api: WeatherApi = WeatherApiProvider.api
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<CitySearchResult>>(emptyList())
    val searchResults: StateFlow<List<CitySearchResult>> = _searchResults.asStateFlow()
    private val _searchHistory = SearchHistoryStore.items
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()

        if (query.isBlank()) {
            _searchResults.value = emptyList()
            _isLoading.value = false
            return
        }

        searchJob = viewModelScope.launch {
            delay(350L)
            _isLoading.value = true
            runCatching { api.searchCities(name = query.trim()) }
                .onSuccess { response ->
                    val cities = response.results.orEmpty().mapNotNull { cityDto ->
                        val name = cityDto.name ?: return@mapNotNull null
                        val lat = cityDto.latitude ?: return@mapNotNull null
                        val lon = cityDto.longitude ?: return@mapNotNull null
                        CitySearchResult(
                            name = name,
                            latitude = lat,
                            longitude = lon,
                            country = cityDto.country
                        )
                    }
                    _searchResults.update { cities }
                    _isLoading.value = false
                }
                .onFailure {
                    _searchResults.update { emptyList() }
                    _isLoading.value = false
                }
        }
    }

    fun onCitySelected(cityName: String) {
        _searchHistory.update { old ->
            listOf(cityName) + old.filterNot { it.equals(cityName, ignoreCase = true) }
        }
    }
}
