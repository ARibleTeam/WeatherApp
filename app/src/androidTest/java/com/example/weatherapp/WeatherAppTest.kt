package com.example.weatherapp

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.weatherapp.data.model.ForecastDay
import com.example.weatherapp.data.model.Weather
import com.example.weatherapp.data.model.WeatherCondition
import com.example.weatherapp.data.repository.WeatherLoadResult
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.ui.TestTags
import com.example.weatherapp.ui.home.HomeViewModel
import com.example.weatherapp.ui.navigation.AppNavigation
import com.example.weatherapp.ui.theme.WeatherAppTheme
import kotlinx.coroutines.delay
import org.junit.Rule
import org.junit.Test

class WeatherAppTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun mainFlow_loadingThenWeatherAndNavigateToSearch() {
        val fakeRepository = object : WeatherRepository {
            override suspend fun getWeather(lat: Double, lon: Double, cityName: String): WeatherLoadResult {
                delay(1200L)
                return WeatherLoadResult(
                    weather = Weather(
                    currentTemperature = 21.0,
                    description = "Ясно",
                    condition = WeatherCondition.SUNNY,
                    forecast = listOf(
                        ForecastDay("2026-04-01", 10.0, 18.0, WeatherCondition.CLOUDY, "Облачно"),
                        ForecastDay("2026-04-02", 11.0, 19.0, WeatherCondition.SUNNY, "Ясно"),
                        ForecastDay("2026-04-03", 12.0, 20.0, WeatherCondition.RAINY, "Дождь"),
                        ForecastDay("2026-04-04", 9.0, 16.0, WeatherCondition.CLOUDY, "Облачно"),
                        ForecastDay("2026-04-05", 8.0, 15.0, WeatherCondition.NIGHT, "Ночь")
                    )
                ),
                    cityName = cityName,
                    latitude = lat,
                    longitude = lon,
                    isOffline = false
                )
            }
        }
        val homeViewModel = HomeViewModel(repository = fakeRepository)

        composeRule.setContent {
            WeatherAppTheme {
                AppNavigation(homeViewModel = homeViewModel)
            }
        }

        composeRule.onNodeWithTag(TestTags.LOADING_INDICATOR).assertExists()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasTestTag(TestTags.WEATHER_CARD)).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag(TestTags.WEATHER_CARD).assertExists()

        composeRule.onNodeWithContentDescription("Поиск города").performClick()
        composeRule.onNodeWithTag(TestTags.SEARCH_BAR).assertExists()
    }
}
