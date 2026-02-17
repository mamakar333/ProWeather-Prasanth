package com.example.proweather.domain.model

/**
 * Domain model representing wind information.
 *
 * @property speed Wind speed in meters/second
 * @property degrees Wind direction in degrees (meteorological)
 * @property gust Wind gust speed in meters/second (optional)
 */
data class Wind(
    val speed: Double,
    val degrees: Int,
    val gust: Double? = null
) {
    /**
     * Wind speed in miles per hour
     */
    val speedMph: Double
        get() = speed * 2.237

    /**
     * Wind speed in kilometers per hour
     */
    val speedKmh: Double
        get() = speed * 3.6

    /**
     * Wind direction as compass direction (N, NE, E, SE, S, SW, W, NW)
     */
    val direction: String
        get() = when (degrees) {
            in 0..22 -> "N"
            in 23..67 -> "NE"
            in 68..112 -> "E"
            in 113..157 -> "SE"
            in 158..202 -> "S"
            in 203..247 -> "SW"
            in 248..292 -> "W"
            in 293..337 -> "NW"
            in 338..360 -> "N"
            else -> "N/A"
        }

    /**
     * Get formatted wind speed with direction
     *
     * @param useMetric If true, returns km/h; otherwise returns mph
     * @return Formatted wind string (e.g., "15 mph NE")
     */
    fun getFormatted(useMetric: Boolean = false): String {
        val speedValue = if (useMetric) speedKmh.toInt() else speedMph.toInt()
        val unit = if (useMetric) "km/h" else "mph"
        return "$speedValue $unit $direction"
    }
}
