package com.example.proweather.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proweather.data.remote.NetworkResult
import com.example.proweather.domain.model.CitySuggestion
import com.example.proweather.domain.model.WeatherData
import com.example.proweather.domain.usecase.AddSavedCityUseCase
import com.example.proweather.domain.usecase.GetLastSearchedCityUseCase
import com.example.proweather.domain.usecase.GetSavedCitiesUseCase
import com.example.proweather.domain.usecase.GetTemperatureUnitUseCase
import com.example.proweather.domain.usecase.GetWeatherByCityUseCase
import com.example.proweather.domain.usecase.GetWeatherByLocationUseCase
import com.example.proweather.domain.usecase.RemoveSavedCityUseCase
import com.example.proweather.domain.usecase.SearchCitiesUseCase
import com.example.proweather.presentation.state.WeatherUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the weather screen with multi-city support.
 *
 * This is the central state manager for the entire weather app. It follows the MVVM
 * (Model-View-ViewModel) architecture pattern and uses Hilt for dependency injection.
 *
 * ## Key Responsibilities:
 * 1. **Multi-City Management**: Tracks weather for multiple saved cities simultaneously
 * 2. **Search & Autocomplete**: Provides debounced city search with suggestions
 * 3. **State Management**: Maintains loading, success, and error states for each city
 * 4. **Preferences**: Handles temperature units (°F/°C) and search history
 * 5. **Location Services**: Manages location permission and current location weather
 * 6. **Persistence**: Saves/loads cities using DataStore for offline support
 *
 * ## State Flow Architecture:
 * - All state is exposed as StateFlow for reactive UI updates
 * - Uses MutableStateFlow internally, exposes immutable StateFlow publicly
 * - Observes multiple data sources (preferences, saved cities, etc.)
 *
 * ## Key Features:
 * - **Debounced Search**: Waits 300ms after user stops typing before fetching suggestions
 * - **Smart Fetching**: Only fetches NEW cities, preserves existing data to prevent flickering
 * - **Error Handling**: Tracks errors per-city, allows individual retry/dismiss
 * - **Auto-location**: Requests location permission on first launch automatically
 * - **Search History**: Maintains last 4 searches for quick access
 */
@OptIn(FlowPreview::class)
@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val getWeatherByCityUseCase: GetWeatherByCityUseCase,
    private val getWeatherByLocationUseCase: GetWeatherByLocationUseCase,
    private val getTemperatureUnitUseCase: GetTemperatureUnitUseCase,
    private val searchCitiesUseCase: SearchCitiesUseCase,
    private val getSavedCitiesUseCase: GetSavedCitiesUseCase,
    private val addSavedCityUseCase: AddSavedCityUseCase,
    private val removeSavedCityUseCase: RemoveSavedCityUseCase,
    private val getLastSearchedCityUseCase: GetLastSearchedCityUseCase,
    private val repository: com.example.proweather.domain.repository.WeatherRepository
) : ViewModel() {

    // ==================== UI State ====================
    // Main UI state for the weather screen
    // Can be: Initial (empty), Loading, Success (with city data), or Error
    // This drives the entire UI layout (show cards, loading, error, etc.)
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Initial)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    // ==================== Temperature Preference ====================
    // Temperature unit preference: true = Celsius (°C), false = Fahrenheit (°F)
    // Default is Fahrenheit for US users
    // Persisted in DataStore and synced across app restarts
    private val _useCelsius = MutableStateFlow(false)
    val useCelsius: StateFlow<Boolean> = _useCelsius.asStateFlow()

    // ==================== Search State ====================
    // Current text in the search field
    // Debounced for 300ms before triggering API calls
    // Updated as user types in SearchScreen
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // List of city suggestions from Geocoding API
    // Updated when search query changes (after debounce)
    // Each suggestion contains: name, state, country, lat/lon
    private val _citySuggestions = MutableStateFlow<List<CitySuggestion>>(emptyList())
    val citySuggestions: StateFlow<List<CitySuggestion>> = _citySuggestions.asStateFlow()

    // Whether to display the suggestions dropdown in SearchScreen
    // True when we have suggestions and query is valid (2+ chars)
    // False when query is too short or no results found
    private val _showSuggestions = MutableStateFlow(false)
    val showSuggestions: StateFlow<Boolean> = _showSuggestions.asStateFlow()

    // Whether the add city dialog is visible (legacy - now uses navigation)
    // Kept for backward compatibility but not actively used
    private val _showAddCityDialog = MutableStateFlow(false)
    val showAddCityDialog: StateFlow<Boolean> = _showAddCityDialog.asStateFlow()

    // ==================== Navigation State ====================
    // Selected weather data for navigating to detail screen
    // Set when user clicks on a weather card
    // Null when on home screen, populated when navigating to detail
    private val _selectedWeatherData = MutableStateFlow<WeatherData?>(null)
    val selectedWeatherData: StateFlow<WeatherData?> = _selectedWeatherData.asStateFlow()

    // ==================== First Launch Location ====================
    // Flag to trigger automatic location permission request on first app launch
    // True only on very first app open (never requested before)
    // Set to false after permission dialog shown (granted or denied)
    // Prevents annoying the user with repeated permission requests
    private val _shouldRequestLocationOnFirstLaunch = MutableStateFlow(false)
    val shouldRequestLocationOnFirstLaunch: StateFlow<Boolean> = _shouldRequestLocationOnFirstLaunch.asStateFlow()

    // ==================== Search History ====================
    // List of most recent 4 search queries
    // Displayed in SearchScreen when search field is empty
    // Clicking a history item fills the search field
    // Persisted in DataStore across app restarts
    private val _searchHistory = MutableStateFlow<List<String>>(emptyList())
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    private var searchSuggestionsJob: Job? = null

    init {
        // Load temperature unit preference
        observeTemperatureUnit()

        // Observe saved cities and load their weather
        observeSavedCities()

        // Auto-load the last searched city on app launch
        loadLastSearchedCity()

        // Observe search query for debounced autocomplete
        observeSearchQuery()

        // Observe search history
        observeSearchHistory()

        // Check if we should request location on first launch
        checkFirstLaunchLocationRequest()
    }

    /**
     * Observe temperature unit changes and update UI state accordingly.
     */
    private fun observeTemperatureUnit() {
        getTemperatureUnitUseCase()
            .onEach { useCelsius ->
                _useCelsius.value = useCelsius

                // Update current weather data with new temperature unit
                val currentState = _uiState.value
                if (currentState is WeatherUiState.Success) {
                    _uiState.value = currentState.copy(useCelsius = useCelsius)
                }
            }
            .launchIn(viewModelScope)
    }

    /**
     * Observe saved cities from DataStore and fetch weather data intelligently.
     *
     * This function implements smart fetching to prevent flickering:
     * - On first load: Fetches all saved cities
     * - On updates: Only fetches NEW cities, preserves existing data
     * - On deletions: Removes cities from UI state
     *
     * The Flow from getSavedCitiesUseCase emits whenever the saved cities
     * list changes (add/remove operations trigger new emissions).
     *
     * ## Flow:
     * 1. Empty list → Show Initial state (empty screen)
     * 2. First time (currentState = null) → Fetch ALL cities
     * 3. Subsequent updates → Only fetch cities not in current state
     * 4. Handle deletions → Remove from UI state
     *
     * This approach prevents:
     * - Flickering when adding new cities (existing cards stay stable)
     * - Unnecessary API calls (don't re-fetch existing data)
     * - Poor UX (loading indicators only for new cities)
     */
    private fun observeSavedCities() {
        getSavedCitiesUseCase()
            .onEach { savedCities ->
                if (savedCities.isEmpty()) {
                    // No saved cities, show initial state (empty screen with "Add City" prompt)
                    _uiState.value = WeatherUiState.Initial
                } else {
                    // Get current state to determine what to fetch
                    val currentState = _uiState.value as? WeatherUiState.Success

                    if (currentState == null) {
                        // FIRST TIME LOAD: No existing state, fetch all cities
                        // This happens on app launch or after clearing all cities
                        fetchWeatherForCities(savedCities)
                    } else {
                        // INCREMENTAL UPDATE: We have existing state, be smart about fetching

                        // Get cities that already have data
                        val existingCityKeys = currentState.cities.keys

                        // Find cities that are new (in savedCities but not in existingCityKeys)
                        // Filter out cities we already have data for
                        val newCities = savedCities.filter { it !in existingCityKeys }

                        if (newCities.isNotEmpty()) {
                            // Fetch ONLY the new cities, preserving existing data
                            // This prevents flickering of existing cards
                            fetchWeatherForCities(newCities)
                        }

                        // HANDLE DELETIONS: Remove cities that are no longer saved
                        // Find cities in UI state but not in saved list (user deleted them)
                        val citiesToRemove = existingCityKeys.filter { it !in savedCities }
                        if (citiesToRemove.isNotEmpty()) {
                            // Create updated maps without deleted cities
                            val updatedCities = currentState.cities.toMutableMap()
                            val updatedErrors = currentState.errors.toMutableMap()
                            val updatedLoadingCities = currentState.loadingCities.toMutableSet()

                            // Remove deleted cities from all state collections
                            citiesToRemove.forEach { cityKey ->
                                updatedCities.remove(cityKey)      // Remove from cities map
                                updatedErrors.remove(cityKey)      // Remove from errors map (FIX!)
                                updatedLoadingCities.remove(cityKey) // Remove from loading set
                            }

                            // Update UI state to reflect deletions in ALL state collections
                            _uiState.value = currentState.copy(
                                cities = updatedCities,
                                errors = updatedErrors,
                                loadingCities = updatedLoadingCities
                            )
                        }
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    /**
     * Fetch weather data for a list of cities.
     *
     * @param cityNames List of city names to fetch
     */
    private fun fetchWeatherForCities(cityNames: List<String>) {
        viewModelScope.launch {
            // Start with existing state or create new success state
            val currentState = _uiState.value as? WeatherUiState.Success
                ?: WeatherUiState.Success(useCelsius = _useCelsius.value)

            // Mark only NEW cities as loading (preserve existing loading state)
            _uiState.value = currentState.copy(
                loadingCities = currentState.loadingCities + cityNames.toSet()
            )

            // Fetch weather for each city
            cityNames.forEach { cityName ->
                fetchWeatherForSingleCity(cityName)
            }
        }
    }

    /**
     * Fetch weather for a single city and update state.
     *
     * @param cityName City name to fetch
     */
    private suspend fun fetchWeatherForSingleCity(cityName: String) {
        getWeatherByCityUseCase(cityName).collect { result ->
            val currentState = _uiState.value as? WeatherUiState.Success ?: return@collect

            when (result) {
                is NetworkResult.Loading -> {
                    _uiState.value = currentState.copy(
                        loadingCities = currentState.loadingCities + cityName
                    )
                }

                is NetworkResult.Success -> {
                    val updatedCities = currentState.cities.toMutableMap()
                    updatedCities[cityName] = result.data

                    val updatedErrors = currentState.errors.toMutableMap()
                    updatedErrors.remove(cityName)

                    _uiState.value = currentState.copy(
                        cities = updatedCities,
                        loadingCities = currentState.loadingCities - cityName,
                        errors = updatedErrors
                    )
                }

                is NetworkResult.Error -> {
                    val updatedErrors = currentState.errors.toMutableMap()
                    updatedErrors[cityName] = result.message

                    _uiState.value = currentState.copy(
                        loadingCities = currentState.loadingCities - cityName,
                        errors = updatedErrors
                    )
                }
            }
        }
    }

    /**
     * Observe search query changes and trigger debounced city autocomplete.
     */
    private fun observeSearchQuery() {
        _searchQuery
            .debounce(300)
            .distinctUntilChanged()
            .filter { it.length >= 2 }
            .onEach { query ->
                fetchCitySuggestions(query)
            }
            .launchIn(viewModelScope)
    }

    /**
     * Fetch city suggestions from the Geocoding API.
     */
    private fun fetchCitySuggestions(query: String) {
        searchSuggestionsJob?.cancel()
        searchSuggestionsJob = viewModelScope.launch {
            val results = searchCitiesUseCase(query)
            _citySuggestions.value = results
            _showSuggestions.value = results.isNotEmpty()
        }
    }

    /**
     * Observe search history and update state.
     */
    private fun observeSearchHistory() {
        repository.getSearchHistory()
            .onEach { history ->
                _searchHistory.value = history
            }
            .launchIn(viewModelScope)
    }

    /**
     * Auto-load the last searched city on app launch.
     *
     * Checks if there is a previously searched city stored in DataStore.
     * If found and not already in saved cities, adds it so weather data
     * is fetched automatically via observeSavedCities.
     */
    private fun loadLastSearchedCity() {
        viewModelScope.launch {
            val lastCity = getLastSearchedCityUseCase().firstOrNull()
            if (!lastCity.isNullOrBlank()) {
                // Check if city is already saved to avoid duplicates
                val savedCities = getSavedCitiesUseCase().firstOrNull() ?: emptyList()
                if (lastCity !in savedCities) {
                    addSavedCityUseCase(lastCity)
                }
            }
        }
    }

    /**
     * Add a new city to saved list.
     *
     * @param cityName City name to add
     */
    fun addCity(cityName: String) {
        if (cityName.isBlank()) return

        viewModelScope.launch {
            addSavedCityUseCase(cityName.trim())
            _showAddCityDialog.value = false
            _searchQuery.value = ""
            dismissSuggestions()
        }
    }

    /**
     * Select a city from suggestions and add it.
     *
     * Constructs the full query format: "CityName,StateCode,CountryCode"
     * to ensure the correct city is fetched from the API.
     */
    fun selectCitySuggestion(suggestion: CitySuggestion) {
        // Construct full query format for precise city identification
        val cityQuery = buildString {
            append(suggestion.name)
            // Add state code if available (for USA locations)
            if (!suggestion.state.isNullOrBlank()) {
                append(",${suggestion.state}")
            }
            // Always add country code
            append(",${suggestion.country}")
        }

        // Save to search history (just the city name for display)
        viewModelScope.launch {
            repository.addToSearchHistory(suggestion.name)
        }

        addCity(cityQuery)
    }

    /**
     * Remove a city from saved list and immediately clear from UI state.
     *
     * This function does two things:
     * 1. Removes city from DataStore (triggers observeSavedCities flow)
     * 2. Immediately clears from current UI state (instant feedback)
     *
     * The immediate state update prevents delays from DataStore flow propagation
     * and ensures error cards disappear instantly when dismissed.
     *
     * @param cityName City name/key to remove (full format: "Dallas,Texas,US")
     */
    fun removeCity(cityName: String) {
        viewModelScope.launch {
            // Remove from DataStore (persistent storage)
            removeSavedCityUseCase(cityName)

            // ALSO immediately remove from current UI state for instant feedback
            val currentState = _uiState.value as? WeatherUiState.Success
            if (currentState != null) {
                val updatedCities = currentState.cities.toMutableMap()
                val updatedErrors = currentState.errors.toMutableMap()
                val updatedLoadingCities = currentState.loadingCities.toMutableSet()

                // Remove the city from all state collections
                updatedCities.remove(cityName)
                updatedErrors.remove(cityName)  // Clear error immediately!
                updatedLoadingCities.remove(cityName)

                // Update UI state immediately
                _uiState.value = currentState.copy(
                    cities = updatedCities,
                    errors = updatedErrors,
                    loadingCities = updatedLoadingCities
                )
            }
        }
    }

    /**
     * Refresh weather for a specific city.
     *
     * @param cityName City name to refresh
     */
    fun refreshCity(cityName: String) {
        viewModelScope.launch {
            fetchWeatherForSingleCity(cityName)
        }
    }

    /**
     * Refresh weather for all saved cities.
     */
    fun refreshAll() {
        viewModelScope.launch {
            getSavedCitiesUseCase().collect { cities ->
                if (cities.isNotEmpty()) {
                    fetchWeatherForCities(cities)
                }
            }
        }
    }

    /**
     * Show the add city dialog.
     */
    fun showAddCityDialog() {
        _showAddCityDialog.value = true
        _searchQuery.value = ""
    }

    /**
     * Hide the add city dialog.
     */
    fun hideAddCityDialog() {
        _showAddCityDialog.value = false
        _searchQuery.value = ""
        dismissSuggestions()
    }

    /**
     * Dismiss the suggestions dropdown.
     */
    fun dismissSuggestions() {
        _showSuggestions.value = false
        _citySuggestions.value = emptyList()
    }

    /**
     * Fetch weather for current device location.
     *
     * Requires location permission to be granted.
     * Adds the city with full format "CityName,CountryCode" for accuracy.
     */
    fun fetchWeatherForCurrentLocation() {
        viewModelScope.launch {
            getWeatherByLocationUseCase().collect { result ->
                when (result) {
                    is NetworkResult.Success -> {
                        // Add the location-based city to saved cities with full format
                        val location = result.data.location
                        val cityQuery = "${location.cityName},${location.country}"
                        addCity(cityQuery)
                    }
                    is NetworkResult.Error -> {
                        _uiState.value = WeatherUiState.Error(result.message)
                    }
                    else -> {}
                }
            }
        }
    }

    /**
     * Check if location permission is granted.
     */
    fun hasLocationPermission(): Boolean {
        return getWeatherByLocationUseCase.hasLocationPermission()
    }

    /**
     * Toggle temperature unit between Celsius and Fahrenheit.
     */
    fun toggleTemperatureUnit() {
        viewModelScope.launch {
            getTemperatureUnitUseCase.toggle()
        }
    }

    /**
     * Update search query text.
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.length < 2) {
            dismissSuggestions()
        }
    }

    /**
     * Select weather data for detail screen.
     *
     * @param weatherData Weather data to view in detail
     */
    fun selectWeatherData(weatherData: WeatherData) {
        _selectedWeatherData.value = weatherData
    }

    /**
     * Clear selected weather data.
     */
    fun clearSelectedWeatherData() {
        _selectedWeatherData.value = null
    }

    /**
     * Check if we should automatically request location on first launch.
     *
     * Triggers location request if:
     * - App hasn't requested location on first launch before
     * - No saved cities exist yet
     */
    private fun checkFirstLaunchLocationRequest() {
        viewModelScope.launch {
            val hasRequested = repository.hasRequestedLocationOnFirstLaunch()
            if (!hasRequested) {
                // Wait a bit for saved cities to load
                getSavedCitiesUseCase().collect { cities ->
                    if (cities.isEmpty()) {
                        // No saved cities and first launch - trigger automatic location request
                        _shouldRequestLocationOnFirstLaunch.value = true
                    }
                    // Only check once
                    return@collect
                }
            }
        }
    }

    /**
     * Mark that we have requested location on first launch.
     *
     * Call this after the permission dialog has been shown (granted or denied).
     */
    fun markLocationRequestedOnFirstLaunch() {
        viewModelScope.launch {
            repository.setHasRequestedLocationOnFirstLaunch()
            _shouldRequestLocationOnFirstLaunch.value = false
        }
    }

    /**
     * Reset the first launch flag (should be reset).
     */
    fun resetShouldRequestLocationFlag() {
        _shouldRequestLocationOnFirstLaunch.value = false
    }
}
