package com.example.proweather.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Implementation of LocationProvider using Google Play Services.
 *
 * Uses FusedLocationProviderClient for efficient location retrieval.
 *
 * @property context Application context
 * @property fusedLocationClient Google Play Services location client
 */
@Singleton
class LocationProviderImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient
) : LocationProvider {

    /**
     * Get current device location.
     *
     * Checks permissions and location services before attempting to get location.
     * Uses FusedLocationProviderClient for accurate, battery-efficient location.
     *
     * @return LocationResult with coordinates or appropriate error state
     */
    override suspend fun getCurrentLocation(): LocationProvider.LocationResult {
        // Check if location permission is granted
        if (!hasLocationPermission()) {
            return LocationProvider.LocationResult.PermissionDenied
        }

        // Check if location services are enabled
        if (!isLocationEnabled()) {
            return LocationProvider.LocationResult.LocationDisabled
        }

        return try {
            getLastKnownLocation()
        } catch (e: SecurityException) {
            LocationProvider.LocationResult.Error("Location permission denied")
        } catch (e: Exception) {
            LocationProvider.LocationResult.Error(
                e.message ?: "Failed to get location"
            )
        }
    }

    /**
     * Check if location permission is granted.
     *
     * Checks both ACCESS_FINE_LOCATION and ACCESS_COARSE_LOCATION permissions.
     *
     * @return True if either permission is granted
     */
    override fun hasLocationPermission(): Boolean {
        val fineLocationGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseLocationGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fineLocationGranted || coarseLocationGranted
    }

    /**
     * Check if location services are enabled on the device.
     *
     * @return True if location services are enabled
     */
    private fun isLocationEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    /**
     * Get the last known location or current location.
     *
     * Uses suspendCancellableCoroutine to convert Google Play Services callback
     * into a suspend function for coroutine usage.
     *
     * @return LocationResult with coordinates or error
     */
    @Suppress("MissingPermission") // Permission checked before calling this
    private suspend fun getLastKnownLocation(): LocationProvider.LocationResult {
        return suspendCancellableCoroutine { continuation ->
            val cancellationTokenSource = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cancellationTokenSource.token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    continuation.resume(
                        LocationProvider.LocationResult.Success(
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                    )
                } else {
                    continuation.resume(
                        LocationProvider.LocationResult.Error("Unable to get current location")
                    )
                }
            }.addOnFailureListener { exception ->
                continuation.resume(
                    LocationProvider.LocationResult.Error(
                        exception.message ?: "Location request failed"
                    )
                )
            }

            continuation.invokeOnCancellation {
                cancellationTokenSource.cancel()
            }
        }
    }
}
