package com.example.proweather.utils;

import com.example.proweather.domain.model.Location;
import com.example.proweather.domain.model.Temperature;
import com.example.proweather.domain.model.WeatherCondition;
import com.example.proweather.domain.model.WeatherData;
import com.example.proweather.domain.model.Wind;

/**
 * Mock data provider for unit tests.
 * <p>
 * This class is implemented in Java to demonstrate Kotlin-Java interoperability
 * as part of the 10% Java requirement for the project.
 * <p>
 * Provides pre-configured test data for WeatherData and related models.
 */
public final class MockWeatherData {

    /**
     * Create a mock WeatherData instance for testing.
     *
     * @return Mock WeatherData with default test values
     */
    public static WeatherData createMockWeatherData() {
        Location location = new Location(
            "Austin",
            "US",
            30.2672,
            -97.7431
        );

        WeatherCondition condition = new WeatherCondition(
            800,
            "Clear",
            "clear sky",
            "01d"
        );

        Temperature temperature = new Temperature(295.15); // ~22°C, ~72°F
        Temperature feelsLike = new Temperature(293.15); // ~20°C, ~68°F
        Temperature tempMin = new Temperature(293.15);
        Temperature tempMax = new Temperature(297.15);

        Wind wind = new Wind(
            3.5,  // speed in m/s
            180,  // direction in degrees (South)
            null  // no gust
        );

        return new WeatherData(
            location,
            condition,
            temperature,
            feelsLike,
            tempMin,
            tempMax,
            1013,      // pressure in hPa
            65,        // humidity %
            10000,     // visibility in meters
            wind,
            20,        // cloudiness %
            1609459200L,  // sunrise timestamp
            1609506000L,  // sunset timestamp
            1609480800L,  // current timestamp
            -21600     // timezone offset
        );
    }

    /**
     * Create a mock WeatherData with rainy condition.
     *
     * @return Mock WeatherData for rainy weather
     */
    public static WeatherData createMockRainyWeather() {
        WeatherData baseData = createMockWeatherData();

        WeatherCondition rainyCondition = new WeatherCondition(
            500,
            "Rain",
            "light rain",
            "10d"
        );

        // Create new WeatherData with rainy condition
        // Note: In real implementation, you might use a builder pattern or copy function
        return new WeatherData(
            baseData.getLocation(),
            rainyCondition,
            new Temperature(288.15), // cooler temp for rain
            new Temperature(286.15),
            new Temperature(285.15),
            new Temperature(290.15),
            1010,
            85,  // higher humidity
            8000,
            new Wind(5.5, 270, 8.0), // stronger wind with gusts
            90,  // more clouds
            baseData.getSunrise(),
            baseData.getSunset(),
            baseData.getTimestamp(),
            baseData.getTimezone()
        );
    }

    /**
     * Create a mock Location for testing.
     *
     * @param cityName City name
     * @param country Country code
     * @return Mock Location instance
     */
    public static Location createMockLocation(String cityName, String country) {
        return new Location(cityName, country, 0.0, 0.0);
    }

    /**
     * Create a mock Temperature for testing.
     *
     * @param kelvin Temperature in Kelvin
     * @return Mock Temperature instance
     */
    public static Temperature createMockTemperature(double kelvin) {
        return new Temperature(kelvin);
    }

    // Private constructor to prevent instantiation
    private MockWeatherData() {
        throw new AssertionError("Utility class - do not instantiate!");
    }
}
