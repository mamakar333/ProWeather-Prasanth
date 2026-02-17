package com.example.proweather.domain.usecase

import com.example.proweather.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for retrieving the list of saved cities.
 *
 * @property repository Weather repository
 */
class GetSavedCitiesUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    /**
     * Get the list of saved cities.
     *
     * @return Flow emitting list of saved city names
     */
    operator fun invoke(): Flow<List<String>> {
        return repository.getSavedCities()
    }
}
