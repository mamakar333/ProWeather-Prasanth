package com.example.proweather.data.repository

import com.example.proweather.BuildConfig
import com.example.proweather.data.local.WeatherPreferences
import com.example.proweather.data.remote.NetworkResult
import com.example.proweather.data.remote.api.WeatherApiService
import com.example.proweather.data.remote.dto.toCitySuggestion
import com.example.proweather.data.remote.dto.toWeatherData
import com.example.proweather.domain.model.CitySuggestion
import com.example.proweather.domain.model.WeatherData
import com.example.proweather.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val apiService: WeatherApiService,
    private val preferences: WeatherPreferences
) : WeatherRepository {

    override suspend fun getWeatherByCity(cityName: String): Flow<NetworkResult<WeatherData>> = flow {
        try {
            emit(NetworkResult.Loading)

            val apiKey = BuildConfig.WEATHER_API_KEY
            if (apiKey.isBlank() || apiKey == "YOUR_API_KEY_HERE") {
                emit(NetworkResult.Error("API key not configured. Please add your OpenWeatherMap API key to local.properties"))
                return@flow
            }

            val response = apiService.getWeatherByCity(
                cityName = cityName.trim(),
                apiKey = apiKey
            )

            if (response.isSuccessful) {
                val weatherResponse = response.body()
                if (weatherResponse != null) {
                    emit(NetworkResult.Success(weatherResponse.toWeatherData()))
                    saveLastSearchedCity(cityName)
                } else {
                    emit(NetworkResult.Error("Empty response from server"))
                }
            } else {
                emit(NetworkResult.Error(httpErrorMessage(response.code()), response.code()))
            }
        } catch (e: HttpException) {
            emit(NetworkResult.Error("Network error: ${e.message()}", e.code()))
        } catch (e: IOException) {
            emit(NetworkResult.Error("No internet connection. Please check your network and try again."))
        } catch (e: Exception) {
            emit(NetworkResult.Error("An unexpected error occurred: ${e.message ?: "Unknown error"}"))
        }
    }

    override suspend fun getWeatherByCoordinates(
        latitude: Double,
        longitude: Double
    ): Flow<NetworkResult<WeatherData>> = flow {
        try {
            emit(NetworkResult.Loading)

            val apiKey = BuildConfig.WEATHER_API_KEY
            if (apiKey.isBlank() || apiKey == "YOUR_API_KEY_HERE") {
                emit(NetworkResult.Error("API key not configured. Please add your OpenWeatherMap API key to local.properties"))
                return@flow
            }

            val response = apiService.getWeatherByCoordinates(
                latitude = latitude,
                longitude = longitude,
                apiKey = apiKey
            )

            if (response.isSuccessful) {
                val weatherResponse = response.body()
                if (weatherResponse != null) {
                    emit(NetworkResult.Success(weatherResponse.toWeatherData()))
                } else {
                    emit(NetworkResult.Error("Empty response from server"))
                }
            } else {
                emit(NetworkResult.Error(httpErrorMessage(response.code()), response.code()))
            }
        } catch (e: HttpException) {
            emit(NetworkResult.Error("Network error: ${e.message()}", e.code()))
        } catch (e: IOException) {
            emit(NetworkResult.Error("No internet connection. Please check your network and try again."))
        } catch (e: Exception) {
            emit(NetworkResult.Error("An unexpected error occurred: ${e.message ?: "Unknown error"}"))
        }
    }

    override fun getLastSearchedCity(): Flow<String?> = preferences.lastSearchedCityFlow

    override suspend fun saveLastSearchedCity(cityName: String) {
        preferences.saveLastSearchedCity(cityName)
    }

    override fun getTemperatureUnit(): Flow<Boolean> = preferences.useCelsiusFlow

    override suspend fun saveTemperatureUnit(useCelsius: Boolean) {
        preferences.saveTemperatureUnit(useCelsius)
    }

    override suspend fun toggleTemperatureUnit() {
        preferences.toggleTemperatureUnit()
    }

    override suspend fun searchCities(query: String): List<CitySuggestion> {
        return try {
            val apiKey = BuildConfig.WEATHER_API_KEY
            if (apiKey.isBlank()) return emptyList()

            val response = apiService.searchCities(
                query = query.trim(),
                apiKey = apiKey
            )

            if (response.isSuccessful) {
                response.body()?.map { it.toCitySuggestion() } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    override fun getSavedCities(): Flow<List<String>> = preferences.savedCitiesFlow

    override suspend fun addSavedCity(cityName: String) {
        preferences.addSavedCity(cityName)
    }

    override suspend fun removeSavedCity(cityName: String) {
        preferences.removeSavedCity(cityName)
    }

    override suspend fun setHasRequestedLocationOnFirstLaunch() {
        preferences.setHasRequestedLocationOnFirstLaunch()
    }

    override suspend fun hasRequestedLocationOnFirstLaunch(): Boolean {
        return preferences.hasRequestedLocationOnFirstLaunch()
    }

    override suspend fun addToSearchHistory(query: String) {
        preferences.addToSearchHistory(query)
    }

    override fun getSearchHistory(): Flow<List<String>> = preferences.searchHistoryFlow

    private fun httpErrorMessage(code: Int): String = when (code) {
        401 -> "Invalid API key. Please check your OpenWeatherMap API key."
        404 -> "City not found. Please check the city name and try again."
        429 -> "API rate limit exceeded. Please try again later."
        500, 502, 503 -> "Server error. Please try again later."
        else -> "Unable to fetch weather data. Error code: $code"
    }
}
