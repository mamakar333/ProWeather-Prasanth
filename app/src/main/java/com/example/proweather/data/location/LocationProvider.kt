package com.example.proweather.data.location

/**
 * Interface for location services.
 *
 * Abstracts location retrieval to make it testable and independent
 * of Android's location APIs.
 */
interface LocationProvider {

    /**
     * Result class for location operations.
     */
    sealed class LocationResult {
        /**
         * Successfully retrieved location.
         *
         * @property latitude Latitude coordinate
         * @property longitude Longitude coordinate
         */
        data class Success(
            val latitude: Double,
            val longitude: Double
        ) : LocationResult()

        /**
         * Location retrieval failed.
         *
         * @property message Error message
         */
        data class Error(val message: String) : LocationResult()

        /**
         * Location permission not granted.
         */
        data object PermissionDenied : LocationResult()

        /**
         * Location services are disabled.
         */
        data object LocationDisabled : LocationResult()
    }

    /**
     * Get the current device location.
     *
     * @return LocationResult with coordinates or error state
     */
    suspend fun getCurrentLocation(): LocationResult

    /**
     * Check if location permission is granted.
     *
     * @return True if permission is granted, false otherwise
     */
    fun hasLocationPermission(): Boolean
}
