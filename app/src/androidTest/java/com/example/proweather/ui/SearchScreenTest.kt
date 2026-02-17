package com.example.proweather.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.example.proweather.presentation.components.EmptyStateView
import com.example.proweather.ui.theme.ProWeatherTheme
import org.junit.Rule
import org.junit.Test

/**
 * UI tests for search-related components and interactions.
 *
 * Tests verify the search screen empty states, hints, and
 * location-related UI elements render correctly.
 */
class SearchScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /**
     * Test: EmptyStateView without location permission shows grant button.
     */
    @Test
    fun emptyState_withoutPermission_showsGrantButton() {
        composeTestRule.setContent {
            ProWeatherTheme {
                EmptyStateView(
                    onUseLocation = {},
                    hasLocationPermission = false
                )
            }
        }

        composeTestRule.onNodeWithText("Grant Location Permission").assertIsDisplayed()
        // "Use My Location" should NOT be displayed
        composeTestRule.onNodeWithText("Use My Location").assertDoesNotExist()
    }

    /**
     * Test: EmptyStateView with location permission shows use location button.
     */
    @Test
    fun emptyState_withPermission_showsUseLocationButton() {
        composeTestRule.setContent {
            ProWeatherTheme {
                EmptyStateView(
                    onUseLocation = {},
                    hasLocationPermission = true
                )
            }
        }

        composeTestRule.onNodeWithText("Use My Location").assertIsDisplayed()
        // "Grant Location Permission" should NOT be displayed
        composeTestRule.onNodeWithText("Grant Location Permission").assertDoesNotExist()
    }

    /**
     * Test: EmptyStateView displays search icon content description.
     */
    @Test
    fun emptyState_displaysSearchIcon() {
        composeTestRule.setContent {
            ProWeatherTheme {
                EmptyStateView(
                    onUseLocation = {},
                    hasLocationPermission = false
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Search").assertIsDisplayed()
    }

    /**
     * Test: EmptyStateView subtitle text is displayed.
     */
    @Test
    fun emptyState_showsSubtitleText() {
        composeTestRule.setContent {
            ProWeatherTheme {
                EmptyStateView(
                    onUseLocation = {},
                    hasLocationPermission = false
                )
            }
        }

        composeTestRule
            .onNodeWithText("Search for a city to get started\nor use your current location")
            .assertIsDisplayed()
    }
}
