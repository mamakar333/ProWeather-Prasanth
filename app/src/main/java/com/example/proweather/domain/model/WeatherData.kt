package com.example.proweather.domain.model

import java.text.SimpleDateFormat
import java.util.*

/**
 * Main domain model representing complete weather information for a location.
 *
 * This is the primary data model used throughout the presentation layer.
 *
 * @property location Location information
 * @property condition Current weather condition
 * @property temperature Current temperature
 * @property feelsLike "Feels like" temperature
 * @property tempMin Minimum temperature
 * @property tempMax Maximum temperature
 * @property pressure Atmospheric pressure in hPa
 * @property humidity Humidity percentage
 * @property visibility Visibility in meters
 * @property wind Wind information
 * @property cloudiness Cloudiness percentage
 * @property sunrise Sunrise time (Unix timestamp)
 * @property sunset Sunset time (Unix timestamp)
 * @property timestamp Data calculation time (Unix timestamp)
 * @property timezone Timezone offset from UTC in seconds
 */
data class WeatherData(
    val location: Location,
    val condition: WeatherCondition,
    val temperature: Temperature,
    val feelsLike: Temperature,
    val tempMin: Temperature,
    val tempMax: Temperature,
    val pressure: Int,
    val humidity: Int,
    val visibility: Int,
    val wind: Wind,
    val cloudiness: Int,
    val sunrise: Long,
    val sunset: Long,
    val timestamp: Long,
    val timezone: Int
) {
    /**
     * Visibility in miles
     */
    val visibilityMiles: Double
        get() = visibility / 1609.344

    /**
     * Visibility in kilometers
     */
    val visibilityKm: Double
        get() = visibility / 1000.0

    /**
     * Get formatted visibility
     *
     * @param useMetric If true, returns km; otherwise returns miles
     */
    fun getFormattedVisibility(useMetric: Boolean = false): String {
        return if (useMetric) {
            "${"%.1f".format(visibilityKm)} km"
        } else {
            "${"%.1f".format(visibilityMiles)} mi"
        }
    }

    /**
     * Get formatted sunrise time
     *
     * @param use24Hour If true, uses 24-hour format; otherwise uses 12-hour format
     * @return Formatted sunrise time string
     */
    fun getFormattedSunrise(use24Hour: Boolean = false): String {
        return formatTime(sunrise, use24Hour)
    }

    /**
     * Get formatted sunset time
     *
     * @param use24Hour If true, uses 24-hour format; otherwise uses 12-hour format
     * @return Formatted sunset time string
     */
    fun getFormattedSunset(use24Hour: Boolean = false): String {
        return formatTime(sunset, use24Hour)
    }

    /**
     * Get formatted last updated time
     *
     * @return Formatted timestamp string
     */
    fun getFormattedTimestamp(): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp * 1000))
    }

    /**
     * Check if current time is daytime (between sunrise and sunset)
     */
    val isCurrentlyDaytime: Boolean
        get() {
            val currentTime = System.currentTimeMillis() / 1000
            return currentTime in sunrise..sunset
        }

    /**
     * Helper function to format Unix timestamp to time string
     */
    private fun formatTime(timestamp: Long, use24Hour: Boolean): String {
        val pattern = if (use24Hour) "HH:mm" else "hh:mm a"
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp * 1000))
    }
}
