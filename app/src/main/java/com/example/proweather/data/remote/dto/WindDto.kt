package com.example.proweather.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for wind information from API.
 *
 * @property speed Wind speed (meters/second)
 * @property deg Wind direction (degrees)
 * @property gust Wind gust speed (meters/second), optional
 */
data class WindDto(
    @SerializedName("speed")
    val speed: Double,

    @SerializedName("deg")
    val deg: Int,

    @SerializedName("gust")
    val gust: Double? = null
)
