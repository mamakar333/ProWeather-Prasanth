package com.example.proweather.domain.model

/**
 * Domain model representing location information.
 *
 * @property cityName Name of the city
 * @property country Country code (e.g., "US", "GB")
 * @property latitude Latitude coordinate
 * @property longitude Longitude coordinate
 */
data class Location(
    val cityName: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    /**
     * Get formatted location string (e.g., "Austin, US")
     */
    val formatted: String
        get() = "$cityName, $country"

    /**
     * Get coordinates as formatted string
     */
    val coordinates: String
        get() = "Lat: ${"%.2f".format(latitude)}, Lon: ${"%.2f".format(longitude)}"
}
