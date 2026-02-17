package com.example.proweather.data.remote.api

import com.example.proweather.data.remote.dto.GeocodingResponseItem
import com.example.proweather.data.remote.dto.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit service interface for OpenWeatherMap API.
 *
 * Defines all API endpoints for weather data retrieval and geocoding.
 */
interface WeatherApiService {

    /**
     * Get weather data by city name.
     *
     * @param cityName City name, optionally with state code and country code (e.g., "Austin,TX,US")
     * @param apiKey OpenWeatherMap API key
     * @return Response containing WeatherResponse DTO
     */
    @GET(ApiConstants.WEATHER_ENDPOINT)
    suspend fun getWeatherByCity(
        @Query(ApiConstants.QUERY_CITY) cityName: String,
        @Query(ApiConstants.QUERY_API_KEY) apiKey: String
    ): Response<WeatherResponse>

    /**
     * Get weather data by geographic coordinates.
     *
     * @param latitude Latitude coordinate
     * @param longitude Longitude coordinate
     * @param apiKey OpenWeatherMap API key
     * @return Response containing WeatherResponse DTO
     */
    @GET(ApiConstants.WEATHER_ENDPOINT)
    suspend fun getWeatherByCoordinates(
        @Query(ApiConstants.QUERY_LAT) latitude: Double,
        @Query(ApiConstants.QUERY_LON) longitude: Double,
        @Query(ApiConstants.QUERY_API_KEY) apiKey: String
    ): Response<WeatherResponse>

    /**
     * Search for cities by name using the Geocoding API.
     *
     * Uses full URL since the geocoding API has a different base path.
     *
     * @param query City name to search for
     * @param limit Maximum number of results (default 5)
     * @param apiKey OpenWeatherMap API key
     * @return Response containing list of matching cities
     */
    @GET(ApiConstants.GEOCODING_URL)
    suspend fun searchCities(
        @Query(ApiConstants.QUERY_CITY) query: String,
        @Query(ApiConstants.QUERY_LIMIT) limit: Int = ApiConstants.GEOCODING_LIMIT,
        @Query(ApiConstants.QUERY_API_KEY) apiKey: String
    ): Response<List<GeocodingResponseItem>>
}
