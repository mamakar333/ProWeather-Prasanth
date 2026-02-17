package com.example.proweather

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for the ProWeather app.
 *
 * Annotated with @HiltAndroidApp to trigger Hilt's code generation,
 * including a base class for dependency injection that serves as the
 * application-level dependency container.
 */
@HiltAndroidApp
class WeatherApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Any app-level initialization can go here
    }
}
