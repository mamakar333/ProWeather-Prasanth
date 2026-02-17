package com.example.proweather.domain.usecase

import com.example.proweather.domain.repository.WeatherRepository
import javax.inject.Inject

/**
 * Use case for saving the last searched city to local storage.
 *
 * This enables the app to remember the user's last search and
 * auto-load it on next launch.
 *
 * @property repository Weather repository for data access
 */
class SaveLastSearchedCityUseCase @Inject constructor(
    private val repository: WeatherRepository
) {

    /**
     * Execute the use case to save a city name.
     *
     * @param cityName City name to save
     */
    suspend operator fun invoke(cityName: String) {
        if (cityName.isNotBlank()) {
            repository.saveLastSearchedCity(cityName.trim())
        }
    }
}
