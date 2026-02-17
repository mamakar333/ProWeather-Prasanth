package com.example.proweather.data.remote.api;

/**
 * Constants for OpenWeatherMap API configuration.
 * <p>
 * This class is implemented in Java to demonstrate Kotlin-Java interoperability
 * as part of the 10% Java requirement for the project.
 */
public final class ApiConstants {

    /**
     * Base URL for OpenWeatherMap API
     */
    public static final String BASE_URL = "https://api.openweathermap.org/data/2.5/";

    /**
     * Weather endpoint path
     */
    public static final String WEATHER_ENDPOINT = "weather";

    /**
     * Geocoding API full URL for city name search.
     * Uses full URL because the geocoding API has a different base path than weather.
     */
    public static final String GEOCODING_URL = "https://api.openweathermap.org/geo/1.0/direct";

    /**
     * Query parameter for geocoding result limit
     */
    public static final String QUERY_LIMIT = "limit";

    /**
     * Default number of geocoding results to return
     */
    public static final int GEOCODING_LIMIT = 5;

    /**
     * Query parameter for city name
     */
    public static final String QUERY_CITY = "q";

    /**
     * Query parameter for latitude
     */
    public static final String QUERY_LAT = "lat";

    /**
     * Query parameter for longitude
     */
    public static final String QUERY_LON = "lon";

    /**
     * Query parameter for API key
     */
    public static final String QUERY_API_KEY = "appid";

    /**
     * Request timeout in seconds
     */
    public static final int TIMEOUT_SECONDS = 30;

    /**
     * Cache size in bytes (10 MB)
     */
    public static final long CACHE_SIZE = 10 * 1024 * 1024;

    /**
     * Image cache directory name
     */
    public static final String IMAGE_CACHE_DIR = "weather_icons";

    // Private constructor to prevent instantiation
    private ApiConstants() {
        throw new AssertionError("No instances for you!");
    }
}
