package com.example.proweather.domain.usecase

import com.example.proweather.domain.repository.WeatherRepository
import javax.inject.Inject

/**
 * Use case for removing a city from the saved cities list.
 *
 * @property repository Weather repository
 */
class RemoveSavedCityUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    /**
     * Remove a city from the saved cities list.
     *
     * @param cityName City name to remove
     */
    suspend operator fun invoke(cityName: String) {
        repository.removeSavedCity(cityName)
    }
}
