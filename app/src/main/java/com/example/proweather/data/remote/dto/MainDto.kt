package com.example.proweather.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for main weather parameters from API.
 *
 * @property temp Current temperature (Kelvin)
 * @property feelsLike "Feels like" temperature (Kelvin)
 * @property tempMin Minimum temperature (Kelvin)
 * @property tempMax Maximum temperature (Kelvin)
 * @property pressure Atmospheric pressure (hPa)
 * @property humidity Humidity percentage
 * @property seaLevel Sea level pressure (hPa), optional
 * @property groundLevel Ground level pressure (hPa), optional
 */
data class MainDto(
    @SerializedName("temp")
    val temp: Double,

    @SerializedName("feels_like")
    val feelsLike: Double,

    @SerializedName("temp_min")
    val tempMin: Double,

    @SerializedName("temp_max")
    val tempMax: Double,

    @SerializedName("pressure")
    val pressure: Int,

    @SerializedName("humidity")
    val humidity: Int,

    @SerializedName("sea_level")
    val seaLevel: Int? = null,

    @SerializedName("grnd_level")
    val groundLevel: Int? = null
)
