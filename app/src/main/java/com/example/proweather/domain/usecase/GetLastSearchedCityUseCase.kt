package com.example.proweather.domain.usecase

import com.example.proweather.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for retrieving the last searched city from local storage.
 *
 * This is used to auto-load weather data when the app starts,
 * improving user experience by showing their last search immediately.
 *
 * @property repository Weather repository for data access
 */
class GetLastSearchedCityUseCase @Inject constructor(
    private val repository: WeatherRepository
) {

    /**
     * Execute the use case to get the last searched city.
     *
     * @return Flow emitting the last searched city name, or null if none exists
     */
    operator fun invoke(): Flow<String?> {
        return repository.getLastSearchedCity()
    }
}
