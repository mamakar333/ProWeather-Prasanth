package com.example.proweather.utils;

/**
 * Utility class containing user-friendly error messages.
 * <p>
 * This class is implemented in Java to demonstrate Kotlin-Java interoperability
 * as part of the 10% Java requirement for the project.
 * <p>
 * Centralizes error messages for consistency across the app and easier maintenance.
 */
public final class ErrorMessages {

    // Network-related errors
    public static final String NO_INTERNET =
        "No internet connection. Please check your network and try again.";

    public static final String NETWORK_TIMEOUT =
        "Request timed out. Please check your connection and try again.";

    public static final String SERVER_ERROR =
        "Server error occurred. Please try again later.";

    // API-related errors
    public static final String INVALID_API_KEY =
        "Invalid API key. Please check your OpenWeatherMap API key configuration.";

    public static final String RATE_LIMIT_EXCEEDED =
        "API rate limit exceeded. Please try again in a few moments.";

    public static final String CITY_NOT_FOUND =
        "City not found. Please check the city name and try again.";

    // Location-related errors
    public static final String LOCATION_PERMISSION_DENIED =
        "Location permission denied. Please grant location permission or search for a city manually.";

    public static final String LOCATION_SERVICES_DISABLED =
        "Location services are disabled. Please enable location in your device settings.";

    public static final String LOCATION_UNAVAILABLE =
        "Unable to determine your location. Please try searching for a city instead.";

    // Input validation errors
    public static final String EMPTY_CITY_NAME =
        "Please enter a city name.";

    public static final String INVALID_CITY_NAME =
        "Invalid city name. Please use only letters, numbers, and basic punctuation.";

    // General errors
    public static final String UNKNOWN_ERROR =
        "An unexpected error occurred. Please try again.";

    public static final String DATA_PARSING_ERROR =
        "Unable to process weather data. Please try again.";

    /**
     * Get a user-friendly error message for HTTP status codes.
     *
     * @param statusCode HTTP status code
     * @return User-friendly error message
     */
    public static String getHttpErrorMessage(int statusCode) {
        switch (statusCode) {
            case 400:
                return "Invalid request. Please check your input.";
            case 401:
                return INVALID_API_KEY;
            case 404:
                return CITY_NOT_FOUND;
            case 429:
                return RATE_LIMIT_EXCEEDED;
            case 500:
            case 502:
            case 503:
                return SERVER_ERROR;
            default:
                return UNKNOWN_ERROR + " (Error code: " + statusCode + ")";
        }
    }

    /**
     * Format an error message with additional context.
     *
     * @param baseMessage Base error message
     * @param context Additional context or details
     * @return Formatted error message
     */
    public static String formatError(String baseMessage, String context) {
        if (context == null || context.trim().isEmpty()) {
            return baseMessage;
        }
        return baseMessage + "\n\nDetails: " + context;
    }

    // Private constructor to prevent instantiation
    private ErrorMessages() {
        throw new AssertionError("Utility class - do not instantiate!");
    }
}
