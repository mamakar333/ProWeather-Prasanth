package com.example.proweather.data.remote.dto

import com.example.proweather.domain.model.*
import com.google.gson.annotations.SerializedName

/**
 * Main Data Transfer Object for weather API response.
 *
 * This represents the complete response from the OpenWeatherMap API.
 *
 * @property coord Coordinates
 * @property weather List of weather conditions
 * @property base Internal parameter
 * @property main Main weather parameters
 * @property visibility Visibility in meters
 * @property wind Wind information
 * @property clouds Cloudiness information
 * @property dt Data calculation time (Unix timestamp, UTC)
 * @property sys System information (country, sunrise, sunset)
 * @property timezone Timezone offset from UTC in seconds
 * @property id City ID
 * @property name City name
 * @property cod Internal parameter (HTTP status code)
 */
data class WeatherResponse(
    @SerializedName("coord")
    val coord: CoordinatesDto,

    @SerializedName("weather")
    val weather: List<WeatherDto>,

    @SerializedName("base")
    val base: String? = null,

    @SerializedName("main")
    val main: MainDto,

    @SerializedName("visibility")
    val visibility: Int,

    @SerializedName("wind")
    val wind: WindDto,

    @SerializedName("clouds")
    val clouds: CloudsDto,

    @SerializedName("dt")
    val dt: Long,

    @SerializedName("sys")
    val sys: SysDto,

    @SerializedName("timezone")
    val timezone: Int,

    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("cod")
    val cod: Int? = null
)

/**
 * Extension function to convert WeatherResponse DTO to WeatherData domain model.
 *
 * This mapping function transforms the API response structure into our domain model,
 * following clean architecture principles by keeping domain models independent of API structure.
 *
 * @return WeatherData domain model
 */
fun WeatherResponse.toWeatherData(): WeatherData {
    // Get the first weather condition (API returns a list, but usually contains one item)
    val weatherCondition = weather.firstOrNull() ?: throw IllegalStateException("Weather data is empty")

    return WeatherData(
        location = Location(
            cityName = name,
            country = sys.country,
            latitude = coord.lat,
            longitude = coord.lon
        ),
        condition = WeatherCondition(
            id = weatherCondition.id,
            main = weatherCondition.main,
            description = weatherCondition.description,
            icon = weatherCondition.icon
        ),
        temperature = Temperature(kelvin = main.temp),
        feelsLike = Temperature(kelvin = main.feelsLike),
        tempMin = Temperature(kelvin = main.tempMin),
        tempMax = Temperature(kelvin = main.tempMax),
        pressure = main.pressure,
        humidity = main.humidity,
        visibility = visibility,
        wind = Wind(
            speed = wind.speed,
            degrees = wind.deg,
            gust = wind.gust
        ),
        cloudiness = clouds.all,
        sunrise = sys.sunrise,
        sunset = sys.sunset,
        timestamp = dt,
        timezone = timezone
    )
}
