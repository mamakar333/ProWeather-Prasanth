package com.example.proweather.domain.model

/**
 * Domain model representing temperature data with unit conversion support.
 *
 * @property kelvin Temperature in Kelvin (API default unit)
 */
data class Temperature(
    val kelvin: Double
) {
    /**
     * Temperature in Celsius
     */
    val celsius: Double
        get() = kelvin - 273.15

    /**
     * Temperature in Fahrenheit
     */
    val fahrenheit: Double
        get() = (kelvin - 273.15) * 9/5 + 32

    /**
     * Get formatted temperature string based on unit preference
     *
     * @param useCelsius If true, returns Celsius; otherwise returns Fahrenheit
     * @return Formatted temperature string with unit symbol
     */
    fun getFormatted(useCelsius: Boolean = false): String {
        return if (useCelsius) {
            "${celsius.toInt()}°C"
        } else {
            "${fahrenheit.toInt()}°F"
        }
    }

    /**
     * Get temperature value based on unit preference
     *
     * @param useCelsius If true, returns Celsius; otherwise returns Fahrenheit
     * @return Temperature value as Double
     */
    fun getValue(useCelsius: Boolean = false): Double {
        return if (useCelsius) celsius else fahrenheit
    }
}
