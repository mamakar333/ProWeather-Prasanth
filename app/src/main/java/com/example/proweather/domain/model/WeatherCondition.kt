package com.example.proweather.domain.model

/**
 * Domain model representing weather condition details.
 *
 * @property id Weather condition ID (from API)
 * @property main Weather condition main group (Rain, Snow, Clear, etc.)
 * @property description Detailed weather condition description
 * @property icon Weather icon ID from API
 */
data class WeatherCondition(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
) {
    /**
     * Full URL to weather icon image
     */
    val iconUrl: String
        get() = "https://openweathermap.org/img/wn/$icon@2x.png"

    /**
     * Check if it's daytime based on icon code
     */
    val isDaytime: Boolean
        get() = icon.endsWith("d")

    /**
     * Get weather condition category for UI theming
     */
    val category: WeatherCategory
        get() = when (main.lowercase()) {
            "clear" -> WeatherCategory.CLEAR
            "clouds" -> WeatherCategory.CLOUDY
            "rain", "drizzle" -> WeatherCategory.RAINY
            "thunderstorm" -> WeatherCategory.STORMY
            "snow" -> WeatherCategory.SNOWY
            "mist", "smoke", "haze", "dust", "fog", "sand", "ash" -> WeatherCategory.FOGGY
            else -> WeatherCategory.UNKNOWN
        }
}

/**
 * Enum representing weather categories for UI theming and animations
 */
enum class WeatherCategory {
    CLEAR,
    CLOUDY,
    RAINY,
    STORMY,
    SNOWY,
    FOGGY,
    UNKNOWN
}
