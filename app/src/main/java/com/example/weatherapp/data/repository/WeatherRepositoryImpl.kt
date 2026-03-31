package com.example.weatherapp.data.repository

import android.content.Context
import com.example.weatherapp.data.api.WeatherApi
import com.example.weatherapp.data.api.WeatherApiProvider
import com.example.weatherapp.data.api.WeatherDto
import com.example.weatherapp.data.local.WeatherDao
import com.example.weatherapp.data.local.WeatherDatabase
import com.example.weatherapp.data.local.WeatherEntity
import com.example.weatherapp.data.model.ForecastDay
import com.example.weatherapp.data.model.Weather
import com.example.weatherapp.data.model.WeatherCondition
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
class WeatherRepositoryImpl(
    context: Context,
    private val api: WeatherApi = WeatherApiProvider.api,
    private val dao: WeatherDao = WeatherDatabase.getInstance(context).weatherDao(),
    private val gson: Gson = Gson()
) : WeatherRepository {

    override suspend fun getWeather(lat: Double, lon: Double, cityName: String): WeatherLoadResult {
        return runCatching {
            val dto = api.getWeather(latitude = lat, longitude = lon)
            val weather = dto.toDomain()
            dao.upsert(
                WeatherEntity(
                    cityName = cityName,
                    latitude = lat,
                    longitude = lon,
                    currentTemperature = weather.currentTemperature,
                    description = weather.description,
                    condition = weather.condition.name,
                    forecastJson = gson.toJson(weather.forecast),
                    updatedAt = System.currentTimeMillis()
                )
            )
            WeatherLoadResult(
                weather = weather,
                cityName = cityName,
                latitude = lat,
                longitude = lon,
                isOffline = false
            )
        }.getOrElse {
            val cached = dao.getLatest() ?: throw it
            WeatherLoadResult(
                weather = cached.toDomain(),
                cityName = cached.cityName,
                latitude = cached.latitude,
                longitude = cached.longitude,
                isOffline = true
            )
        }
    }

    private fun WeatherDto.toDomain(): Weather {
        val currentTemperature = current?.temperature
            ?: currentWeatherLegacy?.temperature
            ?: 0.0
        val currentCode = current?.weatherCode
            ?: currentWeatherLegacy?.weatherCode
            ?: 0
        val isDay = current?.isDay ?: currentWeatherLegacy?.isDay ?: 1
        val currentCondition = mapCondition(weatherCode = currentCode, isDay = isDay == 1)

        val dates = daily?.dates.orEmpty()
        val codes = daily?.weatherCodes.orEmpty()
        val maxTemps = daily?.maxTemperatures.orEmpty()
        val minTemps = daily?.minTemperatures.orEmpty()
        val forecastSize = listOf(dates.size, codes.size, maxTemps.size, minTemps.size).minOrNull() ?: 0

        val forecast = (0 until forecastSize)
            .map { index ->
                val forecastCode = codes[index]
                val condition = mapCondition(weatherCode = forecastCode, isDay = true)
                ForecastDay(
                    date = dates[index],
                    minTemperature = minTemps[index],
                    maxTemperature = maxTemps[index],
                    condition = condition,
                    description = mapDescription(forecastCode, true)
                )
            }
            .take(5)

        return Weather(
            currentTemperature = currentTemperature,
            description = mapDescription(currentCode, isDay == 1),
            condition = currentCondition,
            forecast = forecast
        )
    }

    private fun mapCondition(weatherCode: Int, isDay: Boolean): WeatherCondition {
        return when {
            weatherCode == 0 && !isDay -> WeatherCondition.NIGHT
            weatherCode == 0 -> WeatherCondition.SUNNY
            weatherCode in listOf(1, 2, 3, 45, 48) -> WeatherCondition.CLOUDY
            weatherCode in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82) -> {
                WeatherCondition.RAINY
            }
            weatherCode in listOf(71, 73, 75, 77, 85, 86) -> WeatherCondition.CLOUDY
            weatherCode in listOf(95, 96, 99) -> WeatherCondition.RAINY
            else -> WeatherCondition.CLOUDY
        }
    }

    private fun mapDescription(weatherCode: Int, isDay: Boolean): String {
        return when (weatherCode) {
            0 -> if (isDay) "Ясно" else "Ясная ночь"
            1 -> "Преимущественно ясно"
            2 -> "Переменная облачность"
            3 -> "Пасмурно"
            45, 48 -> "Туман"
            51, 53, 55 -> "Морось"
            56, 57 -> "Ледяная морось"
            61, 63, 65 -> "Дождь"
            66, 67 -> "Ледяной дождь"
            71, 73, 75, 77 -> "Снег"
            80, 81, 82 -> "Ливень"
            85, 86 -> "Снегопад"
            95, 96, 99 -> "Гроза"
            else -> "Неизвестно"
        }
    }

    private fun WeatherEntity.toDomain(): Weather {
        val forecastType = object : TypeToken<List<ForecastDay>>() {}.type
        val forecast: List<ForecastDay> = gson.fromJson(forecastJson, forecastType) ?: emptyList()
        return Weather(
            currentTemperature = currentTemperature,
            description = description,
            condition = runCatching { WeatherCondition.valueOf(condition) }.getOrDefault(WeatherCondition.CLOUDY),
            forecast = forecast
        )
    }

}
