package com.example.proweather.di

import com.example.proweather.data.remote.api.ApiConstants
import com.example.proweather.data.remote.api.WeatherApiService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hilt module providing network-related dependencies.
 *
 * This module provides Retrofit, OkHttpClient, and related dependencies
 * for API communication.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Provides Gson instance for JSON serialization/deserialization.
     *
     * @return Configured Gson instance
     */
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }

    /**
     * Provides HttpLoggingInterceptor for debugging network requests.
     *
     * Logs the request and response data for development purposes.
     *
     * @return HttpLoggingInterceptor instance
     */
    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    /**
     * Provides configured OkHttpClient.
     *
     * Includes:
     * - Connection timeout
     * - Read timeout
     * - Write timeout
     * - Logging interceptor for debugging
     *
     * @param loggingInterceptor HTTP logging interceptor
     * @return Configured OkHttpClient instance
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(ApiConstants.TIMEOUT_SECONDS.toLong(), TimeUnit.SECONDS)
            .readTimeout(ApiConstants.TIMEOUT_SECONDS.toLong(), TimeUnit.SECONDS)
            .writeTimeout(ApiConstants.TIMEOUT_SECONDS.toLong(), TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    /**
     * Provides Retrofit instance.
     *
     * Configured with:
     * - Base URL from ApiConstants
     * - Gson converter for JSON parsing
     * - Custom OkHttpClient
     *
     * @param okHttpClient Configured OkHttpClient
     * @param gson Gson instance for JSON conversion
     * @return Retrofit instance
     */
    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    /**
     * Provides WeatherApiService implementation.
     *
     * Creates the Retrofit service interface implementation for API calls.
     *
     * @param retrofit Retrofit instance
     * @return WeatherApiService implementation
     */
    @Provides
    @Singleton
    fun provideWeatherApiService(retrofit: Retrofit): WeatherApiService {
        return retrofit.create(WeatherApiService::class.java)
    }
}
