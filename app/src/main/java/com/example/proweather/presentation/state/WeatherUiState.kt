package com.example.proweather.presentation.state

import com.example.proweather.domain.model.WeatherData

/**
 * Sealed class representing the UI state for the weather screen.
 *
 * This provides a type-safe way to handle different states of the UI,
 * ensuring the screen always renders the appropriate view based on state.
 */
sealed class WeatherUiState {
    /**
     * Initial state before any data is loaded.
     *
     * Shows empty state with search prompt.
     */
    data object Initial : WeatherUiState()

    /**
     * Loading state while fetching weather data.
     *
     * Shows loading indicator or skeleton UI.
     */
    data object Loading : WeatherUiState()

    /**
     * Success state with list of weather data for saved cities.
     *
     * Shows weather cards for all saved cities.
     *
     * @property cities Map of city name to weather data
     * @property useCelsius Temperature unit preference
     * @property loadingCities Set of city names currently being loaded
     * @property errors Map of city name to error message
     */
    data class Success(
        val cities: Map<String, WeatherData> = emptyMap(),
        val useCelsius: Boolean = false,
        val loadingCities: Set<String> = emptySet(),
        val errors: Map<String, String> = emptyMap()
    ) : WeatherUiState() {
        /** Helper to get sorted list of weather data */
        val weatherList: List<WeatherData>
            get() = cities.values.toList()

        /** Check if there are any cities loaded */
        val hasCities: Boolean
            get() = cities.isNotEmpty()
    }

    /**
     * Error state when weather fetch fails completely.
     *
     * Shows error message with retry option.
     *
     * @property message User-friendly error message
     */
    data class Error(
        val message: String
    ) : WeatherUiState()

    /**
     * Helper properties for state checks
     */
    val isLoading: Boolean get() = this is Loading
    val isError: Boolean get() = this is Error
    val isSuccess: Boolean get() = this is Success
    val isInitial: Boolean get() = this is Initial
}
