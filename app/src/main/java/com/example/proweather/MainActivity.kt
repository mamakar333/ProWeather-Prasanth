package com.example.proweather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.proweather.presentation.navigation.Screen
import com.example.proweather.presentation.screens.SearchScreen
import com.example.proweather.presentation.screens.WeatherDetailScreen
import com.example.proweather.presentation.screens.WeatherScreen
import com.example.proweather.presentation.viewmodel.WeatherViewModel
import com.example.proweather.ui.theme.ProWeatherTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main activity for the ProWeather app.
 *
 * Annotated with @AndroidEntryPoint to enable Hilt dependency injection.
 * Sets up Compose Navigation with two screens:
 * - Home: Main weather screen with search
 * - Detail: Expanded weather detail view
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProWeatherTheme {
                val navController = rememberNavController()
                val viewModel: WeatherViewModel = hiltViewModel()

                NavHost(
                    navController = navController,
                    startDestination = Screen.Home.route,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(Screen.Home.route) {
                        WeatherScreen(
                            viewModel = viewModel,
                            onWeatherCardClick = { weatherData ->
                                viewModel.selectWeatherData(weatherData)
                                navController.navigate(Screen.Detail.route)
                            },
                            onNavigateToSearch = {
                                navController.navigate(Screen.Search.route)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    composable(Screen.Search.route) {
                        SearchScreen(
                            viewModel = viewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Screen.Detail.route) {
                        val selectedWeatherData by viewModel.selectedWeatherData.collectAsState()
                        val useCelsius by viewModel.useCelsius.collectAsState()

                        // Navigate back if no weather data is selected
                        if (selectedWeatherData == null) {
                            navController.popBackStack()
                        } else {
                            WeatherDetailScreen(
                                weatherData = selectedWeatherData!!,
                                useCelsius = useCelsius,
                                onNavigateBack = {
                                    viewModel.clearSelectedWeatherData()
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
