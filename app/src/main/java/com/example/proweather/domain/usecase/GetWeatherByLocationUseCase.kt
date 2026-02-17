package com.example.proweather.domain.usecase

import com.example.proweather.data.location.LocationProvider
import com.example.proweather.data.remote.NetworkResult
import com.example.proweather.domain.model.WeatherData
import com.example.proweather.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case for fetching weather data based on current device location.
 *
 * Combines location retrieval and weather data fetching into a single operation.
 * Handles location permission checks and location service availability.
 *
 * @property repository Weather repository for data access
 * @property locationProvider Location provider for getting current coordinates
 */
class GetWeatherByLocationUseCase @Inject constructor(
    private val repository: WeatherRepository,
    private val locationProvider: LocationProvider
) {

    /**
     * Execute the use case to get weather data for current location.
     *
     * Flow of operations:
     * 1. Check location permission
     * 2. Get current location
     * 3. Fetch weather data for coordinates
     *
     * @return Flow emitting NetworkResult with WeatherData or appropriate error
     */
    suspend operator fun invoke(): Flow<NetworkResult<WeatherData>> = flow {
        emit(NetworkResult.Loading)

        when (val locationResult = locationProvider.getCurrentLocation()) {
            is LocationProvider.LocationResult.Success -> {
                // Got location, now fetch weather for these coordinates
                repository.getWeatherByCoordinates(
                    latitude = locationResult.latitude,
                    longitude = locationResult.longitude
                ).collect { weatherResult ->
                    emit(weatherResult)
                }
            }

            is LocationProvider.LocationResult.PermissionDenied -> {
                emit(NetworkResult.Error(
                    "Location permission is required to get weather for your current location. " +
                            "Please grant location permission in settings or search for a city manually."
                ))
            }

            is LocationProvider.LocationResult.LocationDisabled -> {
                emit(NetworkResult.Error(
                    "Location services are disabled. Please enable location services " +
                            "in your device settings or search for a city manually."
                ))
            }

            is LocationProvider.LocationResult.Error -> {
                emit(NetworkResult.Error(
                    "Failed to get your location: ${locationResult.message}. " +
                            "You can search for a city manually instead."
                ))
            }
        }
    }

    /**
     * Check if location permission is granted.
     *
     * @return True if permission is granted
     */
    fun hasLocationPermission(): Boolean {
        return locationProvider.hasLocationPermission()
    }
}
