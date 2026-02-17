package com.example.proweather.domain.usecase

import com.example.proweather.data.remote.NetworkResult
import com.example.proweather.domain.model.WeatherData
import com.example.proweather.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for fetching weather data by city name.
 *
 * Encapsulates the business logic for weather retrieval by city,
 * including validation and repository interaction.
 *
 * Following the Single Responsibility Principle, this use case has
 * one clear purpose: get weather data for a given city.
 *
 * @property repository Weather repository for data access
 */
class GetWeatherByCityUseCase @Inject constructor(
    private val repository: WeatherRepository
) {

    /**
     * Execute the use case to get weather data for a city.
     *
     * @param cityName City name, optionally with state/country code
     * @return Flow emitting NetworkResult with WeatherData
     * @throws IllegalArgumentException if city name is blank
     */
    suspend operator fun invoke(cityName: String): Flow<NetworkResult<WeatherData>> {
        require(cityName.isNotBlank()) {
            "City name cannot be empty"
        }

        // Trim whitespace and validate
        val trimmedCity = cityName.trim()

        return repository.getWeatherByCity(trimmedCity)
    }

    /**
     * Validate city name format.
     *
     * Basic validation to ensure the city name meets minimum requirements.
     *
     * @param cityName City name to validate
     * @return True if valid, false otherwise
     */
    fun isValidCityName(cityName: String): Boolean {
        val trimmed = cityName.trim()
        return trimmed.isNotBlank() &&
                trimmed.length >= 2 &&
                trimmed.all { it.isLetterOrDigit() || it in setOf(',', ' ', '-', '.') }
    }
}
