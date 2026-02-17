package com.example.proweather.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.proweather.domain.model.Location
import com.example.proweather.domain.model.Temperature
import com.example.proweather.domain.model.WeatherCondition
import com.example.proweather.domain.model.WeatherData
import com.example.proweather.domain.model.Wind
import com.example.proweather.presentation.components.EmptyStateView
import com.example.proweather.presentation.components.ErrorView
import com.example.proweather.presentation.components.ErrorWeatherCard
import com.example.proweather.presentation.components.LoadingWeatherCard
import com.example.proweather.presentation.components.WeatherCard
import com.example.proweather.ui.theme.ProWeatherTheme
import org.junit.Rule
import org.junit.Test

/**
 * UI tests for weather screen components using Jetpack Compose testing.
 *
 * Tests verify that each component renders correctly with the expected data
 * and responds to user interactions properly.
 */
class WeatherScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // ==================== EmptyStateView Tests ====================

    /**
     * Test: EmptyStateView shows welcome message and location button when no permission.
     */
    @Test
    fun emptyStateView_showsWelcomeMessage_andGrantPermissionButton() {
        composeTestRule.setContent {
            ProWeatherTheme {
                EmptyStateView(
                    onUseLocation = {},
                    hasLocationPermission = false
                )
            }
        }

        composeTestRule.onNodeWithText("Welcome to ProWeather").assertIsDisplayed()
        composeTestRule.onNodeWithText("Grant Location Permission").assertIsDisplayed()
    }

    /**
     * Test: EmptyStateView shows "Use My Location" button when permission is granted.
     */
    @Test
    fun emptyStateView_showsUseLocationButton_whenPermissionGranted() {
        composeTestRule.setContent {
            ProWeatherTheme {
                EmptyStateView(
                    onUseLocation = {},
                    hasLocationPermission = true
                )
            }
        }

        composeTestRule.onNodeWithText("Welcome to ProWeather").assertIsDisplayed()
        composeTestRule.onNodeWithText("Use My Location").assertIsDisplayed()
    }

    // ==================== ErrorView Tests ====================

    /**
     * Test: ErrorView displays error message and retry button.
     */
    @Test
    fun errorView_displaysErrorMessage_andRetryButton() {
        val errorMessage = "No internet connection"

        composeTestRule.setContent {
            ProWeatherTheme {
                ErrorView(
                    message = errorMessage,
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Oops!").assertIsDisplayed()
        composeTestRule.onNodeWithText(errorMessage).assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").assertIsDisplayed()
    }

    /**
     * Test: ErrorView retry button triggers callback.
     */
    @Test
    fun errorView_retryButton_triggersCallback() {
        var retryClicked = false

        composeTestRule.setContent {
            ProWeatherTheme {
                ErrorView(
                    message = "Error occurred",
                    onRetry = { retryClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Retry").performClick()
        assert(retryClicked) { "Retry callback should have been triggered" }
    }

    // ==================== WeatherCard Tests ====================

    /**
     * Test: WeatherCard displays city name and weather data correctly.
     */
    @Test
    fun weatherCard_displaysCityAndWeatherData() {
        val weatherData = createMockWeatherData("Austin", "US")

        composeTestRule.setContent {
            ProWeatherTheme {
                WeatherCard(
                    weatherData = weatherData,
                    useCelsius = false
                )
            }
        }

        composeTestRule.onNodeWithText("Austin").assertIsDisplayed()
        composeTestRule.onNodeWithText("Clear sky").assertIsDisplayed()
    }

    /**
     * Test: WeatherCard displays humidity percentage.
     */
    @Test
    fun weatherCard_displaysHumidity() {
        val weatherData = createMockWeatherData("Dallas", "US")

        composeTestRule.setContent {
            ProWeatherTheme {
                WeatherCard(
                    weatherData = weatherData,
                    useCelsius = false
                )
            }
        }

        composeTestRule.onNodeWithText("65%").assertIsDisplayed()
    }

    // ==================== LoadingWeatherCard Tests ====================

    /**
     * Test: LoadingWeatherCard shows city name when provided.
     */
    @Test
    fun loadingWeatherCard_showsCityName_whenProvided() {
        composeTestRule.setContent {
            ProWeatherTheme {
                LoadingWeatherCard(cityName = "New York")
            }
        }

        composeTestRule.onNodeWithText("New York").assertIsDisplayed()
    }

    /**
     * Test: LoadingWeatherCard shows loading indicator.
     */
    @Test
    fun loadingWeatherCard_showsLoadingIndicator() {
        composeTestRule.setContent {
            ProWeatherTheme {
                LoadingWeatherCard()
            }
        }

        // The loading text should be displayed
        composeTestRule.onNodeWithText("Loading\u2026").assertIsDisplayed()
    }

    // ==================== ErrorWeatherCard Tests ====================

    /**
     * Test: ErrorWeatherCard shows city name and error message.
     */
    @Test
    fun errorWeatherCard_showsCityNameAndError() {
        composeTestRule.setContent {
            ProWeatherTheme {
                ErrorWeatherCard(
                    cityName = "London",
                    errorMessage = "City not found",
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithText("London: City not found").assertIsDisplayed()
    }

    /**
     * Test: ErrorWeatherCard dismiss button triggers callback.
     */
    @Test
    fun errorWeatherCard_dismissButton_triggersCallback() {
        var dismissed = false

        composeTestRule.setContent {
            ProWeatherTheme {
                ErrorWeatherCard(
                    cityName = "Invalid City",
                    errorMessage = "Not found",
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Dismiss error").performClick()
        assert(dismissed) { "Dismiss callback should have been triggered" }
    }

    // ==================== Helper Functions ====================

    /**
     * Create mock WeatherData for testing.
     */
    private fun createMockWeatherData(
        cityName: String,
        country: String
    ): WeatherData {
        return WeatherData(
            location = Location(cityName, country, 30.27, -97.74),
            condition = WeatherCondition(800, "Clear", "Clear sky", "01d"),
            temperature = Temperature(295.15),
            feelsLike = Temperature(293.15),
            tempMin = Temperature(293.15),
            tempMax = Temperature(297.15),
            pressure = 1013,
            humidity = 65,
            visibility = 10000,
            wind = Wind(3.5, 180, null),
            cloudiness = 20,
            sunrise = 1609459200L,
            sunset = 1609506000L,
            timestamp = 1609480800L,
            timezone = -21600
        )
    }
}
