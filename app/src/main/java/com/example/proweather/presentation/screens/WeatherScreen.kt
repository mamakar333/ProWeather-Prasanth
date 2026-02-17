package com.example.proweather.presentation.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.proweather.R
import com.example.proweather.domain.model.WeatherData
import com.example.proweather.presentation.components.EmptyStateView
import com.example.proweather.presentation.components.ErrorView
import com.example.proweather.presentation.components.ErrorWeatherCard
import com.example.proweather.presentation.components.LoadingWeatherCard
import com.example.proweather.presentation.components.WeatherCard
import com.example.proweather.presentation.state.WeatherUiState
import com.example.proweather.presentation.viewmodel.WeatherViewModel

/**
 * Main weather screen composable with multi-city support.
 *
 * Displays list of weather cards for saved cities.
 * Handles:
 * - Multiple city weather cards in a scrollable list
 * - Add city dialog with autocomplete
 * - Long-press to remove city functionality
 * - Location-based weather
 * - Loading, error, and empty states
 * - Temperature unit toggle
 * - Navigation to detail screen on card click
 *
 * @param viewModel Weather ViewModel (injected by Hilt)
 * @param onWeatherCardClick Callback when a weather card is clicked, receives the WeatherData
 * @param modifier Optional modifier
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    onWeatherCardClick: (WeatherData) -> Unit = {},
    onNavigateToSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val useCelsius by viewModel.useCelsius.collectAsState()
    val shouldRequestLocationOnFirstLaunch by viewModel.shouldRequestLocationOnFirstLaunch.collectAsState()

    // State for delete confirmation dialog
    var cityToDelete by remember { mutableStateOf<String?>(null) }

    // Location permission launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        // Mark that we've requested location on first launch (whether granted or denied)
        viewModel.markLocationRequestedOnFirstLaunch()

        if (fineLocationGranted || coarseLocationGranted) {
            viewModel.fetchWeatherForCurrentLocation()
        }
    }

    // Automatically request location permission on first app launch
    LaunchedEffect(shouldRequestLocationOnFirstLaunch) {
        if (shouldRequestLocationOnFirstLaunch) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.app_name)) },
                actions = {
                    // Temperature unit toggle in top bar
                    FilterChip(
                        selected = useCelsius,
                        onClick = { viewModel.toggleTemperatureUnit() },
                        label = { Text(if (useCelsius) stringResource(R.string.celsius_unit) else stringResource(R.string.fahrenheit_unit)) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                },
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToSearch
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_city)
                )
            }
        }
    ) { paddingValues ->
        // Content based on UI state
        when (val state = uiState) {
            is WeatherUiState.Initial -> {
                EmptyStateView(
                    onUseLocation = {
                        if (viewModel.hasLocationPermission()) {
                            viewModel.fetchWeatherForCurrentLocation()
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    hasLocationPermission = viewModel.hasLocationPermission(),
                    modifier = Modifier.padding(paddingValues)
                )
            }

            is WeatherUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is WeatherUiState.Success -> {
                if (!state.hasCities) {
                    // Show empty state if no cities are saved
                    EmptyStateView(
                        onUseLocation = {
                            if (viewModel.hasLocationPermission()) {
                                viewModel.fetchWeatherForCurrentLocation()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        hasLocationPermission = viewModel.hasLocationPermission(),
                        modifier = Modifier.padding(paddingValues)
                    )
                } else {
                    // Display list of weather cards
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = paddingValues.calculateTopPadding() + 8.dp,
                            bottom = paddingValues.calculateBottomPadding() + 80.dp // Extra space for FAB
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Hint text
                        item {
                            Text(
                                text = stringResource(R.string.card_hint),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            )
                        }

                        // Weather cards for all saved cities (loaded, loading, or error)
                        // Collect all city keys from all states
                        val allCityKeys = (state.cities.keys + state.loadingCities + state.errors.keys).toList()

                        items(
                            count = allCityKeys.size,
                            key = { index ->
                                // Use index-based key to ensure uniqueness
                                "${allCityKeys[index]}_$index"
                            }
                        ) { index ->
                            val cityKey = allCityKeys[index]
                            val cityName = cityKey.split(",").firstOrNull() ?: cityKey
                            val weatherData = state.cities[cityKey]
                            val error = state.errors[cityKey]
                            val isLoading = state.loadingCities.contains(cityKey)

                            when {
                                // Priority 1: Show error card if there's an error
                                // Error cards are compact and only show close button
                                error != null -> {
                                    ErrorWeatherCard(
                                        cityName = cityName,
                                        errorMessage = error,
                                        onDismiss = { viewModel.removeCity(cityKey) }
                                    )
                                }
                                // Priority 2: Show loading card if loading and no data yet
                                weatherData == null && isLoading -> {
                                    LoadingWeatherCard(
                                        cityName = cityName
                                    )
                                }
                                // Priority 3: Show normal card if we have data
                                weatherData != null -> {
                                    WeatherCard(
                                        weatherData = weatherData,
                                        useCelsius = useCelsius,
                                        modifier = Modifier.combinedClickable(
                                            onClick = { onWeatherCardClick(weatherData) },
                                            onLongClick = { cityToDelete = cityKey }
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            is WeatherUiState.Error -> {
                ErrorView(
                    message = state.message,
                    onRetry = { viewModel.refreshAll() },
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }

    // Delete confirmation dialog
    cityToDelete?.let { cityKey ->
        // Extract just the city name from the full key for display
        val displayName = cityKey.split(",").firstOrNull() ?: cityKey
        DeleteConfirmationDialog(
            cityName = displayName,
            onConfirm = {
                viewModel.removeCity(cityKey)  // Use full key for deletion
                cityToDelete = null
            },
            onDismiss = {
                cityToDelete = null
            }
        )
    }
}

/**
 * Dialog for confirming city deletion.
 */
@Composable
private fun DeleteConfirmationDialog(
    cityName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.remove_city_title)) },
        text = {
            Text(stringResource(R.string.remove_city_message, cityName))
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(stringResource(R.string.delete_action), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel_action))
            }
        }
    )
}
