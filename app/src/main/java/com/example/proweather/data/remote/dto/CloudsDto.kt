package com.example.proweather.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for cloudiness information from API.
 *
 * @property all Cloudiness percentage
 */
data class CloudsDto(
    @SerializedName("all")
    val all: Int
)
