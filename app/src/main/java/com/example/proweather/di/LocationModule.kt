package com.example.proweather.di

import android.content.Context
import com.example.proweather.data.location.LocationProvider
import com.example.proweather.data.location.LocationProviderImpl
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for location-related dependencies.
 *
 * Provides Google Play Services location client and location provider implementation.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class LocationModule {

    /**
     * Binds LocationProvider interface to its implementation.
     *
     * @param locationProviderImpl Concrete implementation
     * @return LocationProvider interface
     */
    @Binds
    @Singleton
    abstract fun bindLocationProvider(
        locationProviderImpl: LocationProviderImpl
    ): LocationProvider

    companion object {
        /**
         * Provides FusedLocationProviderClient from Google Play Services.
         *
         * This is the recommended API for location services on Android,
         * providing battery-efficient location updates.
         *
         * @param context Application context
         * @return FusedLocationProviderClient instance
         */
        @Provides
        @Singleton
        fun provideFusedLocationProviderClient(
            @ApplicationContext context: Context
        ): FusedLocationProviderClient {
            return LocationServices.getFusedLocationProviderClient(context)
        }
    }
}
