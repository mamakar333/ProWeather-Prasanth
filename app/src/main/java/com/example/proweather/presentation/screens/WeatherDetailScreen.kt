package com.example.proweather.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.example.proweather.R
import com.example.proweather.domain.model.WeatherCategory
import com.example.proweather.domain.model.WeatherData
import com.example.proweather.presentation.state.WeatherUiState
import com.example.proweather.presentation.viewmodel.WeatherViewModel
import com.example.proweather.ui.theme.*

/**
 * Detailed weather information screen.
 *
 * Displays comprehensive weather data with an expanded layout:
 * - Large weather icon and description header
 * - Temperature details (current, feels like, min, max)
 * - Atmospheric conditions (humidity, pressure, visibility, cloudiness)
 * - Wind details (speed, direction, gusts)
 * - Sun schedule (sunrise, sunset)
 * - Location coordinates
 *
 * @param weatherData The weather data to display
 * @param useCelsius Temperature unit preference
 * @param onNavigateBack Callback to navigate back to the home screen
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WeatherDetailScreen(
    weatherData: WeatherData,
    useCelsius: Boolean,
    onNavigateBack: () -> Unit
) {

    val backgroundGradient = getDetailGradient(
        category = weatherData.condition.category,
        isDaytime = weatherData.condition.isDaytime
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(weatherData.location.cityName, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = backgroundGradient)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Weather icon and condition
                AsyncImage(
                    model = weatherData.condition.iconUrl,
                    contentDescription = weatherData.condition.description,
                    modifier = Modifier.size(120.dp),
                    contentScale = ContentScale.Fit
                )

                Text(
                    text = weatherData.condition.description.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Location
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = weatherData.location.formatted,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Main temperature display
                Text(
                    text = weatherData.temperature.getFormatted(useCelsius),
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 72.sp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(R.string.feels_like, weatherData.feelsLike.getFormatted(useCelsius)),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Min / Max temperatures
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.high_temp, weatherData.tempMax.getFormatted(useCelsius)),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(R.string.low_temp, weatherData.tempMin.getFormatted(useCelsius)),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.8f),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Atmospheric Conditions Card
                DetailSectionCard(title = stringResource(R.string.atmospheric_conditions)) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DetailMetricItem(
                            icon = Icons.Rounded.Opacity,
                            label = stringResource(R.string.humidity_label),
                            value = stringResource(R.string.percentage_value, weatherData.humidity),
                            modifier = Modifier.weight(1f)
                        )
                        DetailMetricItem(
                            icon = Icons.Rounded.Speed,
                            label = stringResource(R.string.pressure_label),
                            value = stringResource(R.string.pressure_value, weatherData.pressure),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DetailMetricItem(
                            icon = Icons.Rounded.Visibility,
                            label = stringResource(R.string.visibility_label),
                            value = weatherData.getFormattedVisibility(!useCelsius),
                            modifier = Modifier.weight(1f)
                        )
                        DetailMetricItem(
                            icon = Icons.Rounded.Cloud,
                            label = stringResource(R.string.cloudiness_label),
                            value = stringResource(R.string.percentage_value, weatherData.cloudiness),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Wind Card
                DetailSectionCard(title = stringResource(R.string.wind_section)) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DetailMetricItem(
                            icon = Icons.Rounded.Air,
                            label = stringResource(R.string.speed_label),
                            value = weatherData.wind.getFormatted(!useCelsius),
                            modifier = Modifier.weight(1f)
                        )
                        DetailMetricItem(
                            icon = Icons.Rounded.Navigation,
                            label = stringResource(R.string.direction_label),
                            value = stringResource(R.string.direction_value, weatherData.wind.direction, weatherData.wind.degrees),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (weatherData.wind.gust != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        val gustUnit = if (!useCelsius) "km/h" else "mph"
                        val gustSpeed = if (!useCelsius) weatherData.wind.gust * 3.6 else weatherData.wind.gust * 2.237
                        DetailMetricItem(
                            icon = Icons.Rounded.Air,
                            label = stringResource(R.string.gusts_label),
                            value = stringResource(R.string.gust_value, gustSpeed.toInt(), gustUnit),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Sun Schedule Card
                DetailSectionCard(title = stringResource(R.string.sun_schedule)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = stringResource(R.string.sunrise_label),
                                tint = Color(0xFFFDB813),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.sunrise_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = weatherData.getFormattedSunrise(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.WbTwilight,
                                contentDescription = stringResource(R.string.sunset_label),
                                tint = Color(0xFFFF6B35),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.sunset_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = weatherData.getFormattedSunset(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Coordinates Card
                DetailSectionCard(title = stringResource(R.string.location_details)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.latitude_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "%.4f°".format(weatherData.location.latitude),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.longitude_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "%.4f°".format(weatherData.location.longitude),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Last updated
                Text(
                    text = stringResource(R.string.last_updated, weatherData.getFormattedTimestamp()),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Reusable section card for the detail screen.
 */
@Composable
private fun DetailSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

/**
 * Individual metric item for the detail screen.
 */
@Composable
private fun DetailMetricItem(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Get background gradient for the detail screen.
 */
@Composable
private fun getDetailGradient(category: WeatherCategory, isDaytime: Boolean): Brush {
    return if (!isDaytime) {
        Brush.verticalGradient(
            colors = listOf(NightTop, NightBottom, Color(0xFF020617))
        )
    } else {
        when (category) {
            WeatherCategory.CLEAR -> Brush.verticalGradient(
                colors = listOf(SunnyTop, SunnyBottom, Color(0xFFD97706))
            )
            WeatherCategory.CLOUDY -> Brush.verticalGradient(
                colors = listOf(CloudyTop, CloudyBottom, Color(0xFF475569))
            )
            WeatherCategory.RAINY -> Brush.verticalGradient(
                colors = listOf(RainyTop, RainyBottom, Color(0xFF1E3A5F))
            )
            WeatherCategory.STORMY -> Brush.verticalGradient(
                colors = listOf(StormyTop, StormyBottom, Color(0xFF0A0F1A))
            )
            WeatherCategory.SNOWY -> Brush.verticalGradient(
                colors = listOf(SnowyTop, SnowyBottom, Color(0xFF60A5FA))
            )
            WeatherCategory.FOGGY -> Brush.verticalGradient(
                colors = listOf(FoggyTop, FoggyBottom, Color(0xFF4B5563))
            )
            WeatherCategory.UNKNOWN -> Brush.verticalGradient(
                colors = listOf(Primary, PrimaryDark, Color(0xFF0D47A1))
            )
        }
    }
}
