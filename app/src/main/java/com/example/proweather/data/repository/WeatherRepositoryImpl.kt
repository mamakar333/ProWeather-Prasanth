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

/**
 * Implementation of WeatherRepository interface.
 *
 * Handles data retrieval from the OpenWeatherMap API and local preferences storage.
 * Implements error handling and data transformation from DTO to domain models.
 *
 * @property apiService Retrofit API service for weather data
 * @property preferences DataStore preferences for local storage
 */
@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val apiService: WeatherApiService,
    private val preferences: WeatherPreferences
) : WeatherRepository {

    /**
     * Get weather data for a specific city.
     *
     * Handles network errors, HTTP errors, and data transformation.
     *
     * @param cityName City name with optional state/country code
     * @return Flow emitting NetworkResult states (Loading, Success, Error)
     */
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
                    val weatherData = weatherResponse.toWeatherData()
                    emit(NetworkResult.Success(weatherData))

                    // Save the successfully searched city
                    saveLastSearchedCity(cityName)
                } else {
                    emit(NetworkResult.Error("Empty response from server"))
                }
            } else {
                val errorMessage = when (response.code()) {
                    401 -> "Invalid API key. Please check your OpenWeatherMap API key."
                    404 -> "City not found. Please check the city name and try again."
                    429 -> "API rate limit exceeded. Please try again later."
                    500, 502, 503 -> "Server error. Please try again later."
                    else -> "Unable to fetch weather data. Error code: ${response.code()}"
                }
                emit(NetworkResult.Error(errorMessage, response.code()))
            }
        } catch (e: HttpException) {
            emit(NetworkResult.Error(
                message = "Network error: ${e.message()}",
                code = e.code()
            ))
        } catch (e: IOException) {
            emit(NetworkResult.Error(
                message = "No internet connection. Please check your network and try again."
            ))
        } catch (e: Exception) {
            emit(NetworkResult.Error(
                message = "An unexpected error occurred: ${e.message ?: "Unknown error"}"
            ))
        }
    }

    /**
     * Get weather data for geographic coordinates.
     *
     * Handles network errors, HTTP errors, and data transformation.
     *
     * @param latitude Latitude coordinate
     * @param longitude Longitude coordinate
     * @return Flow emitting NetworkResult states (Loading, Success, Error)
     */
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
                    val weatherData = weatherResponse.toWeatherData()
                    emit(NetworkResult.Success(weatherData))
                } else {
                    emit(NetworkResult.Error("Empty response from server"))
                }
            } else {
                val errorMessage = when (response.code()) {
                    401 -> "Invalid API key. Please check your OpenWeatherMap API key."
                    404 -> "Location not found."
                    429 -> "API rate limit exceeded. Please try again later."
                    500, 502, 503 -> "Server error. Please try again later."
                    else -> "Unable to fetch weather data. Error code: ${response.code()}"
                }
                emit(NetworkResult.Error(errorMessage, response.code()))
            }
        } catch (e: HttpException) {
            emit(NetworkResult.Error(
                message = "Network error: ${e.message()}",
                code = e.code()
            ))
        } catch (e: IOException) {
            emit(NetworkResult.Error(
                message = "No internet connection. Please check your network and try again."
            ))
        } catch (e: Exception) {
            emit(NetworkResult.Error(
                message = "An unexpected error occurred: ${e.message ?: "Unknown error"}"
            ))
        }
    }

    /**
     * Get the last searched city from preferences.
     *
     * @return Flow emitting the last searched city name, or null
     */
    override fun getLastSearchedCity(): Flow<String?> {
        return preferences.lastSearchedCityFlow
    }

    /**
     * Save the last searched city to preferences.
     *
     * @param cityName City name to save
     */
    override suspend fun saveLastSearchedCity(cityName: String) {
        preferences.saveLastSearchedCity(cityName)
    }

    /**
     * Get temperature unit preference.
     *
     * @return Flow emitting true for Celsius, false for Fahrenheit
     */
    override fun getTemperatureUnit(): Flow<Boolean> {
        return preferences.useCelsiusFlow
    }

    /**
     * Save temperature unit preference.
     *
     * @param useCelsius True for Celsius, false for Fahrenheit
     */
    override suspend fun saveTemperatureUnit(useCelsius: Boolean) {
        preferences.saveTemperatureUnit(useCelsius)
    }

    /**
     * Toggle temperature unit between Celsius and Fahrenheit.
     */
    override suspend fun toggleTemperatureUnit() {
        preferences.toggleTemperatureUnit()
    }

    /**
     * Search for cities matching a query using the Geocoding API.
     *
     * Returns an empty list on any error to keep the UI clean.
     *
     * @param query City name to search for
     * @return List of matching city suggestions
     */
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

    /**
     * Get the list of saved cities from preferences.
     *
     * @return Flow emitting list of saved city names
     */
    override fun getSavedCities(): Flow<List<String>> {
        return preferences.savedCitiesFlow
    }

    /**
     * Add a city to the saved cities list.
     *
     * @param cityName City name to add
     */
    override suspend fun addSavedCity(cityName: String) {
        preferences.addSavedCity(cityName)
    }

    /**
     * Remove a city from the saved cities list.
     *
     * @param cityName City name to remove
     */
    override suspend fun removeSavedCity(cityName: String) {
        preferences.removeSavedCity(cityName)
    }

    /**
     * Mark that location permission was requested on first launch.
     */
    override suspend fun setHasRequestedLocationOnFirstLaunch() {
        preferences.setHasRequestedLocationOnFirstLaunch()
    }

    /**
     * Check if location permission was already requested on first launch.
     *
     * @return True if already requested, false otherwise
     */
    override suspend fun hasRequestedLocationOnFirstLaunch(): Boolean {
        return preferences.hasRequestedLocationOnFirstLaunch()
    }

    /**
     * Add a search query to history.
     *
     * @param query Search query to add
     */
    override suspend fun addToSearchHistory(query: String) {
        preferences.addToSearchHistory(query)
    }

    /**
     * Get search history flow (most recent 4 searches).
     *
     * @return Flow of recent search queries
     */
    override fun getSearchHistory(): Flow<List<String>> {
        return preferences.searchHistoryFlow
    }
}
