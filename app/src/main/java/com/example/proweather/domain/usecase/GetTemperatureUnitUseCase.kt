package com.example.proweather.domain.usecase

import com.example.proweather.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for managing temperature unit preferences.
 *
 * Handles retrieving and toggling between Celsius and Fahrenheit.
 *
 * @property repository Weather repository for data access
 */
class GetTemperatureUnitUseCase @Inject constructor(
    private val repository: WeatherRepository
) {

    /**
     * Get the current temperature unit preference.
     *
     * @return Flow emitting true for Celsius, false for Fahrenheit
     */
    operator fun invoke(): Flow<Boolean> {
        return repository.getTemperatureUnit()
    }

    /**
     * Toggle temperature unit between Celsius and Fahrenheit.
     */
    suspend fun toggle() {
        repository.toggleTemperatureUnit()
    }

    /**
     * Set a specific temperature unit.
     *
     * @param useCelsius True for Celsius, false for Fahrenheit
     */
    suspend fun setUnit(useCelsius: Boolean) {
        repository.saveTemperatureUnit(useCelsius)
    }
}
