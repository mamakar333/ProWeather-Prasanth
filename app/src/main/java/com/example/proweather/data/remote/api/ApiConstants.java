package com.example.proweather.data.remote.api;

/**
 * OpenWeatherMap API constants.
 * Written in Java for Kotlin-Java interop (10% Java requirement).
 */
public final class ApiConstants {

    public static final String BASE_URL = "https://api.openweathermap.org/data/2.5/";
    public static final String WEATHER_ENDPOINT = "weather";

    // Geocoding uses a different base path than weather
    public static final String GEOCODING_URL = "https://api.openweathermap.org/geo/1.0/direct";

    public static final String QUERY_LIMIT = "limit";
    public static final int GEOCODING_LIMIT = 5;
    public static final String QUERY_CITY = "q";
    public static final String QUERY_LAT = "lat";
    public static final String QUERY_LON = "lon";
    public static final String QUERY_API_KEY = "appid";

    public static final int TIMEOUT_SECONDS = 30;
    public static final long CACHE_SIZE = 10 * 1024 * 1024; // 10 MB
    public static final String IMAGE_CACHE_DIR = "weather_icons";

    private ApiConstants() {
        throw new AssertionError("No instances for you!");
    }
}
