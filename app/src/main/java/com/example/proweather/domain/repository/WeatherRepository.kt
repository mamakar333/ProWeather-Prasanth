package com.example.proweather.domain.repository

import com.example.proweather.data.remote.NetworkResult
import com.example.proweather.domain.model.CitySuggestion
import com.example.proweather.domain.model.WeatherData
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for weather data operations.
 *
 * This interface defines the contract for weather data retrieval,
 * abstracting the data source implementation details from the domain layer.
 *
 * Following the Repository pattern from Clean Architecture, this allows
 * the presentation layer to remain independent of data source specifics.
 */
interface WeatherRepository {

    /**
     * Get weather data for a specific city.
     *
     * @param cityName City name, optionally with state/country code (e.g., "Austin,TX,US")
     * @return Flow emitting NetworkResult with WeatherData
     */
    suspend fun getWeatherByCity(cityName: String): Flow<NetworkResult<WeatherData>>

    /**
     * Get weather data for geographic coordinates.
     *
     * @param latitude Latitude coordinate
     * @param longitude Longitude coordinate
     * @return Flow emitting NetworkResult with WeatherData
     */
    suspend fun getWeatherByCoordinates(
        latitude: Double,
        longitude: Double
    ): Flow<NetworkResult<WeatherData>>

    /**
     * Get the last searched city name from local storage.
     *
     * @return Flow emitting the last searched city name, or null if none exists
     */
    fun getLastSearchedCity(): Flow<String?>

    /**
     * Save a city name as the last searched city.
     *
     * @param cityName City name to save
     */
    suspend fun saveLastSearchedCity(cityName: String)

    /**
     * Get temperature unit preference.
     *
     * @return Flow emitting true for Celsius, false for Fahrenheit
     */
    fun getTemperatureUnit(): Flow<Boolean>

    /**
     * Save temperature unit preference.
     *
     * @param useCelsius True for Celsius, false for Fahrenheit
     */
    suspend fun saveTemperatureUnit(useCelsius: Boolean)

    /**
     * Toggle temperature unit between Celsius and Fahrenheit.
     */
    suspend fun toggleTemperatureUnit()

    /**
     * Search for cities matching a query using the Geocoding API.
     *
     * @param query City name to search for
     * @return List of matching city suggestions, or empty list on error
     */
    suspend fun searchCities(query: String): List<CitySuggestion>

    /**
     * Get the list of saved cities.
     *
     * @return Flow emitting list of saved city names
     */
    fun getSavedCities(): Flow<List<String>>

    /**
     * Add a city to the saved cities list.
     *
     * @param cityName City name to add
     */
    suspend fun addSavedCity(cityName: String)

    /**
     * Remove a city from the saved cities list.
     *
     * @param cityName City name to remove
     */
    suspend fun removeSavedCity(cityName: String)

    /**
     * Mark that location permission was requested on first launch.
     */
    suspend fun setHasRequestedLocationOnFirstLaunch()

    /**
     * Check if location permission was already requested on first launch.
     *
     * @return True if already requested, false otherwise
     */
    suspend fun hasRequestedLocationOnFirstLaunch(): Boolean

    /**
     * Add a search query to history.
     *
     * @param query Search query to add
     */
    suspend fun addToSearchHistory(query: String)

    /**
     * Get search history flow (most recent 4 searches).
     *
     * @return Flow of recent search queries
     */
    fun getSearchHistory(): Flow<List<String>>
}
