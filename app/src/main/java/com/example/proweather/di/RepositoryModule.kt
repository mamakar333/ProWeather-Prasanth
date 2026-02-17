package com.example.proweather.di

import com.example.proweather.data.repository.WeatherRepositoryImpl
import com.example.proweather.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing repository implementations.
 *
 * This module binds repository interfaces to their concrete implementations,
 * following the dependency inversion principle of clean architecture.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /**
     * Binds WeatherRepository interface to its implementation.
     *
     * This allows the domain layer to depend on the abstraction (interface)
     * rather than the concrete implementation, making the code more testable
     * and flexible.
     *
     * @param weatherRepositoryImpl Concrete implementation of WeatherRepository
     * @return WeatherRepository interface
     */
    @Binds
    @Singleton
    abstract fun bindWeatherRepository(
        weatherRepositoryImpl: WeatherRepositoryImpl
    ): WeatherRepository
}
