package com.example.proweather.domain.model

/**
 * Domain model representing a city suggestion from geocoding search.
 *
 * @property name City name
 * @property state State or province (nullable, not all countries have states)
 * @property country ISO 3166-1 alpha-2 country code
 * @property latitude Latitude coordinate
 * @property longitude Longitude coordinate
 */
data class CitySuggestion(
    val name: String,
    val state: String?,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    /**
     * Display name combining city, state, and country.
     * e.g. "Austin, Texas, US" or "London, GB"
     */
    val displayName: String
        get() = buildString {
            append(name)
            if (!state.isNullOrBlank()) {
                append(", $state")
            }
            append(", $country")
        }
}
