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

    // UI state - drives the entire weather screen layout
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Initial)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    // Temperature unit: true = Celsius, false = Fahrenheit
    private val _useCelsius = MutableStateFlow(false)
    val useCelsius: StateFlow<Boolean> = _useCelsius.asStateFlow()

    // Search field text, debounced before triggering API calls
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // City suggestions from geocoding API
    private val _citySuggestions = MutableStateFlow<List<CitySuggestion>>(emptyList())
    val citySuggestions: StateFlow<List<CitySuggestion>> = _citySuggestions.asStateFlow()

    // Whether to show the suggestions dropdown
    private val _showSuggestions = MutableStateFlow(false)
    val showSuggestions: StateFlow<Boolean> = _showSuggestions.asStateFlow()

    private val _showAddCityDialog = MutableStateFlow(false)
    val showAddCityDialog: StateFlow<Boolean> = _showAddCityDialog.asStateFlow()

    // Selected city for the detail screen
    private val _selectedWeatherData = MutableStateFlow<WeatherData?>(null)
    val selectedWeatherData: StateFlow<WeatherData?> = _selectedWeatherData.asStateFlow()

    // Auto location request on first launch only
    private val _shouldRequestLocationOnFirstLaunch = MutableStateFlow(false)
    val shouldRequestLocationOnFirstLaunch: StateFlow<Boolean> = _shouldRequestLocationOnFirstLaunch.asStateFlow()

    // Recent searches (max 4)
    private val _searchHistory = MutableStateFlow<List<String>>(emptyList())
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    private var searchSuggestionsJob: Job? = null

    init {
        observeTemperatureUnit()
        observeSavedCities()
        loadLastSearchedCity()
        observeSearchQuery()
        observeSearchHistory()
        checkFirstLaunchLocationRequest()
    }

    private fun observeTemperatureUnit() {
        getTemperatureUnitUseCase()
            .onEach { useCelsius ->
                _useCelsius.value = useCelsius

                val currentState = _uiState.value
                if (currentState is WeatherUiState.Success) {
                    _uiState.value = currentState.copy(useCelsius = useCelsius)
                }
            }
            .launchIn(viewModelScope)
    }

    /**
     * Watches saved cities and fetches weather data, but only for newly added cities
     * to avoid refetching everything and causing the cards to flicker.
     */
    private fun observeSavedCities() {
        getSavedCitiesUseCase()
            .onEach { savedCities ->
                if (savedCities.isEmpty()) {
                    _uiState.value = WeatherUiState.Initial
                } else {
                    val currentState = _uiState.value as? WeatherUiState.Success

                    if (currentState == null) {
                        // First load - fetch all
                        fetchWeatherForCities(savedCities)
                    } else {
                        // Only fetch cities we don't already have
                        val existingCityKeys = currentState.cities.keys
                        val newCities = savedCities.filter { it !in existingCityKeys }

                        if (newCities.isNotEmpty()) {
                            fetchWeatherForCities(newCities)
                        }

                        // Clean up removed cities from state
                        val citiesToRemove = existingCityKeys.filter { it !in savedCities }
                        if (citiesToRemove.isNotEmpty()) {
                            val updatedCities = currentState.cities.toMutableMap()
                            val updatedErrors = currentState.errors.toMutableMap()
                            val updatedLoadingCities = currentState.loadingCities.toMutableSet()

                            citiesToRemove.forEach { cityKey ->
                                updatedCities.remove(cityKey)
                                updatedErrors.remove(cityKey)
                                updatedLoadingCities.remove(cityKey)
                            }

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

    private fun fetchWeatherForCities(cityNames: List<String>) {
        viewModelScope.launch {
            val currentState = _uiState.value as? WeatherUiState.Success
                ?: WeatherUiState.Success(useCelsius = _useCelsius.value)

            _uiState.value = currentState.copy(
                loadingCities = currentState.loadingCities + cityNames.toSet()
            )

            cityNames.forEach { cityName ->
                fetchWeatherForSingleCity(cityName)
            }
        }
    }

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

    // Debounce search input by 300ms to avoid spamming the geocoding API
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

    private fun fetchCitySuggestions(query: String) {
        searchSuggestionsJob?.cancel()
        searchSuggestionsJob = viewModelScope.launch {
            val results = searchCitiesUseCase(query)
            _citySuggestions.value = results
            _showSuggestions.value = results.isNotEmpty()
        }
    }

    private fun observeSearchHistory() {
        repository.getSearchHistory()
            .onEach { history ->
                _searchHistory.value = history
            }
            .launchIn(viewModelScope)
    }

    // If there's a previously searched city, auto-add it on launch
    private fun loadLastSearchedCity() {
        viewModelScope.launch {
            val lastCity = getLastSearchedCityUseCase().firstOrNull()
            if (!lastCity.isNullOrBlank()) {
                val savedCities = getSavedCitiesUseCase().firstOrNull() ?: emptyList()
                if (lastCity !in savedCities) {
                    addSavedCityUseCase(lastCity)
                }
            }
        }
    }

    fun addCity(cityName: String) {
        if (cityName.isBlank()) return

        viewModelScope.launch {
            addSavedCityUseCase(cityName.trim())
            _showAddCityDialog.value = false
            _searchQuery.value = ""
            dismissSuggestions()
        }
    }

    // Builds the full "CityName,State,Country" key for the API
    fun selectCitySuggestion(suggestion: CitySuggestion) {
        val cityQuery = buildString {
            append(suggestion.name)
            if (!suggestion.state.isNullOrBlank()) {
                append(",${suggestion.state}")
            }
            append(",${suggestion.country}")
        }

        viewModelScope.launch {
            repository.addToSearchHistory(suggestion.name)
        }

        addCity(cityQuery)
    }

    /**
     * Removes a city from the saved list and immediately clears it from the UI.
     * We update state directly here instead of waiting for the DataStore flow
     * to propagate, so error cards disappear instantly when dismissed.
     */
    fun removeCity(cityName: String) {
        viewModelScope.launch {
            removeSavedCityUseCase(cityName)

            // Immediately clear from UI state for instant feedback
            val currentState = _uiState.value as? WeatherUiState.Success
            if (currentState != null) {
                val updatedCities = currentState.cities.toMutableMap()
                val updatedErrors = currentState.errors.toMutableMap()
                val updatedLoadingCities = currentState.loadingCities.toMutableSet()

                updatedCities.remove(cityName)
                updatedErrors.remove(cityName)
                updatedLoadingCities.remove(cityName)

                _uiState.value = currentState.copy(
                    cities = updatedCities,
                    errors = updatedErrors,
                    loadingCities = updatedLoadingCities
                )
            }
        }
    }

    fun refreshCity(cityName: String) {
        viewModelScope.launch {
            fetchWeatherForSingleCity(cityName)
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            getSavedCitiesUseCase().collect { cities ->
                if (cities.isNotEmpty()) {
                    fetchWeatherForCities(cities)
                }
            }
        }
    }

    fun showAddCityDialog() {
        _showAddCityDialog.value = true
        _searchQuery.value = ""
    }

    fun hideAddCityDialog() {
        _showAddCityDialog.value = false
        _searchQuery.value = ""
        dismissSuggestions()
    }

    fun dismissSuggestions() {
        _showSuggestions.value = false
        _citySuggestions.value = emptyList()
    }

    fun fetchWeatherForCurrentLocation() {
        viewModelScope.launch {
            getWeatherByLocationUseCase().collect { result ->
                when (result) {
                    is NetworkResult.Success -> {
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

    fun hasLocationPermission(): Boolean {
        return getWeatherByLocationUseCase.hasLocationPermission()
    }

    fun toggleTemperatureUnit() {
        viewModelScope.launch {
            getTemperatureUnitUseCase.toggle()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.length < 2) {
            dismissSuggestions()
        }
    }

    fun selectWeatherData(weatherData: WeatherData) {
        _selectedWeatherData.value = weatherData
    }

    fun clearSelectedWeatherData() {
        _selectedWeatherData.value = null
    }

    // Request location only on first ever launch, and only if no cities are saved
    private fun checkFirstLaunchLocationRequest() {
        viewModelScope.launch {
            val hasRequested = repository.hasRequestedLocationOnFirstLaunch()
            if (!hasRequested) {
                getSavedCitiesUseCase().collect { cities ->
                    if (cities.isEmpty()) {
                        _shouldRequestLocationOnFirstLaunch.value = true
                    }
                    return@collect
                }
            }
        }
    }

    fun markLocationRequestedOnFirstLaunch() {
        viewModelScope.launch {
            repository.setHasRequestedLocationOnFirstLaunch()
            _shouldRequestLocationOnFirstLaunch.value = false
        }
    }

    fun resetShouldRequestLocationFlag() {
        _shouldRequestLocationOnFirstLaunch.value = false
    }
}
