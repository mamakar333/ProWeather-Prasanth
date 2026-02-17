package com.example.proweather.domain.usecase

import com.example.proweather.domain.model.CitySuggestion
import com.example.proweather.domain.repository.WeatherRepository
import javax.inject.Inject

/**
 * Use case for searching cities via the Geocoding API.
 *
 * Encapsulates the business logic for city autocomplete search.
 *
 * @property repository Weather repository
 */
class SearchCitiesUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    /**
     * Search for cities matching the given query.
     *
     * @param query City name to search for (minimum 2 characters)
     * @return List of matching city suggestions
     */
    suspend operator fun invoke(query: String): List<CitySuggestion> {
        if (query.length < 2) return emptyList()
        return repository.searchCities(query)
    }
}
