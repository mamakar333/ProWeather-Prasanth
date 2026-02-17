package com.example.proweather.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for system information from API.
 *
 * @property type Internal parameter
 * @property id Internal parameter
 * @property country Country code (e.g., "US", "GB")
 * @property sunrise Sunrise time (Unix timestamp, UTC)
 * @property sunset Sunset time (Unix timestamp, UTC)
 */
data class SysDto(
    @SerializedName("type")
    val type: Int? = null,

    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("country")
    val country: String,

    @SerializedName("sunrise")
    val sunrise: Long,

    @SerializedName("sunset")
    val sunset: Long
)
