package com.example.proweather.data.remote.dto

import com.example.proweather.domain.model.CitySuggestion
import com.google.gson.annotations.SerializedName

/**
 * DTO for OpenWeatherMap Geocoding API response.
 *
 * Each item represents a matching city/location.
 */
data class GeocodingResponseItem(
    @SerializedName("name") val name: String,
    @SerializedName("lat") val lat: Double,
    @SerializedName("lon") val lon: Double,
    @SerializedName("country") val country: String,
    @SerializedName("state") val state: String? = null
)

/**
 * Map geocoding DTO to domain model.
 */
fun GeocodingResponseItem.toCitySuggestion(): CitySuggestion {
    return CitySuggestion(
        name = name,
        state = state,
        country = country,
        latitude = lat,
        longitude = lon
    )
}
