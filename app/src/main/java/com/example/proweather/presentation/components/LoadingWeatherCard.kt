package com.example.proweather.presentation.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.proweather.R

/**
 * Loading placeholder card shown while fetching weather data from API.
 *
 * This component provides visual feedback to users while weather data is being loaded.
 * It uses a shimmer animation effect to indicate that content is loading.
 *
 * ## Design:
 * - Shows skeleton/placeholder boxes where actual data will appear
 * - Animated shimmer effect (pulsing alpha transparency)
 * - Displays city name if known, or shimmer placeholder if not
 * - Circular progress indicator on the right side
 * - Matches the layout of the actual WeatherCard for smooth transition
 *
 * ## When Used:
 * - City is being added and API call is in progress
 * - Initial fetch when app launches with saved cities
 * - Manual refresh of a city's weather data
 *
 * ## Animation Details:
 * - Infinite loop animation (never stops while visible)
 * - Alpha transitions from 0.3 to 0.7 over 1 second
 * - Reverse repeat mode (smooth back-and-forth pulsing)
 * - Creates "breathing" shimmer effect on placeholder boxes
 *
 * @param cityName Optional name of the city being loaded (e.g., "Dallas")
 *                 If provided, shows actual name. If null, shows shimmer placeholder.
 * @param modifier Optional Compose modifier for customization
 */
@Composable
fun LoadingWeatherCard(
    cityName: String? = null,
    modifier: Modifier = Modifier
) {
    // Create infinite transition for shimmer animation
    // This runs continuously while the composable is visible
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")

    // Animate alpha value to create shimmer effect
    // Alpha goes from 0.3 (more transparent) to 0.7 (less transparent)
    // Over 1000ms (1 second) in each direction
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,         // Start dim
        targetValue = 0.7f,           // End brighter
        animationSpec = infiniteRepeatable(
            animation = tween(1000),  // 1 second duration
            repeatMode = RepeatMode.Reverse  // Go back and forth
        ),
        label = "shimmer"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp, vertical = 0.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left section: Shimmer placeholders
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (cityName != null) {
                    // Show actual city name if available
                    Text(
                        text = cityName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    // Shimmer placeholder for city name
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = shimmerAlpha)
                            )
                    )
                }

                // Shimmer placeholder for description
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = shimmerAlpha * 0.7f)
                        )
                )

                // Shimmer placeholders for stats
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = shimmerAlpha * 0.6f)
                            )
                    )
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = shimmerAlpha * 0.6f)
                            )
                    )
                }
            }

            // Right section: Loading indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = stringResource(R.string.loading_text),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
