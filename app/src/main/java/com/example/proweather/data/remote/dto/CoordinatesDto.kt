package com.example.proweather.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for coordinates information from API.
 *
 * @property lon Longitude
 * @property lat Latitude
 */
data class CoordinatesDto(
    @SerializedName("lon")
    val lon: Double,

    @SerializedName("lat")
    val lat: Double
)
