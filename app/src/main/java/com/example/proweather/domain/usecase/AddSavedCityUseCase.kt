package com.example.proweather.domain.usecase

import com.example.proweather.domain.repository.WeatherRepository
import javax.inject.Inject

/**
 * Use case for adding a city to the saved cities list.
 *
 * @property repository Weather repository
 */
class AddSavedCityUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    /**
     * Add a city to the saved cities list.
     *
     * @param cityName City name to add
     */
    suspend operator fun invoke(cityName: String) {
        repository.addSavedCity(cityName.trim())
    }
}
