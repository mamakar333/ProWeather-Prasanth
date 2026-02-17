package com.example.proweather.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.example.proweather.R
import com.example.proweather.domain.model.WeatherCategory
import com.example.proweather.domain.model.WeatherData
import com.example.proweather.ui.theme.*

/**
 * Compact weather card component for multi-city list view.
 *
 * Shows essential information:
 * - City name
 * - Weather icon and description
 * - Current temperature
 * - Key metrics (humidity, wind)
 *
 * @property weatherData Weather data to display
 * @property useCelsius Temperature unit preference
 * @property modifier Optional modifier
 */
@Composable
fun WeatherCard(
    weatherData: WeatherData,
    useCelsius: Boolean,
    modifier: Modifier = Modifier
) {
    // Determine background gradient based on weather condition
    val backgroundGradient = getWeatherGradient(
        category = weatherData.condition.category,
        isDaytime = weatherData.condition.isDaytime
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp, vertical = 0.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = backgroundGradient)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left section: Location and weather details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // City name with location icon
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = stringResource(R.string.cd_location),
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = weatherData.location.cityName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Weather description
                Text(
                    text = weatherData.condition.description.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Quick stats (humidity and wind) with white text
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Humidity
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Opacity,
                            contentDescription = stringResource(R.string.humidity_label),
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${weatherData.humidity}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }

                    // Wind
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Air,
                            contentDescription = stringResource(R.string.wind_section),
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = weatherData.wind.getFormatted(!useCelsius),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Right section: Temperature and weather icon
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Temperature
                Text(
                    text = weatherData.temperature.getFormatted(useCelsius),
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp
                )

                // Weather icon
                AsyncImage(
                    model = weatherData.condition.iconUrl,
                    contentDescription = weatherData.condition.description,
                    modifier = Modifier.size(50.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

/**
 * Get weather-themed gradient based on condition.
 *
 * @param category Weather category
 * @param isDaytime Whether it's daytime
 * @return Gradient brush for background
 */
@Composable
private fun getWeatherGradient(category: WeatherCategory, isDaytime: Boolean): Brush {
    return if (!isDaytime) {
        Brush.horizontalGradient(
            colors = listOf(NightTop, NightBottom)
        )
    } else {
        when (category) {
            WeatherCategory.CLEAR -> Brush.horizontalGradient(
                colors = listOf(SunnyTop, SunnyBottom)
            )
            WeatherCategory.CLOUDY -> Brush.horizontalGradient(
                colors = listOf(CloudyTop, CloudyBottom)
            )
            WeatherCategory.RAINY -> Brush.horizontalGradient(
                colors = listOf(RainyTop, RainyBottom)
            )
            WeatherCategory.STORMY -> Brush.horizontalGradient(
                colors = listOf(StormyTop, StormyBottom)
            )
            WeatherCategory.SNOWY -> Brush.horizontalGradient(
                colors = listOf(SnowyTop, SnowyBottom)
            )
            WeatherCategory.FOGGY -> Brush.horizontalGradient(
                colors = listOf(FoggyTop, FoggyBottom)
            )
            WeatherCategory.UNKNOWN -> Brush.horizontalGradient(
                colors = listOf(Primary, PrimaryDark)
            )
        }
    }
}
