package com.example.proweather.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for weather condition from API.
 *
 * @property id Weather condition ID
 * @property main Weather condition main group
 * @property description Weather condition description
 * @property icon Weather icon code
 */
data class WeatherDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("main")
    val main: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("icon")
    val icon: String
)
