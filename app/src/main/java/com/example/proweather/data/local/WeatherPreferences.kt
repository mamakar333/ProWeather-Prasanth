package com.example.proweather.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DataStore implementation for persisting weather app preferences and data.
 *
 * Handles storage of:
 * - Last searched city
 * - Temperature unit preference (Celsius vs Fahrenheit)
 * - Theme preference
 *
 * @property context Application context for DataStore access
 */
@Singleton
class WeatherPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        // DataStore instance
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
            name = "weather_preferences"
        )

        // Preference keys
        private val LAST_SEARCHED_CITY = stringPreferencesKey("last_searched_city")
        private val SAVED_CITIES = stringSetPreferencesKey("saved_cities")
        private val SEARCH_HISTORY = stringSetPreferencesKey("search_history")
        private val USE_CELSIUS = booleanPreferencesKey("use_celsius")
        private val USE_DARK_THEME = booleanPreferencesKey("use_dark_theme")
        private val USE_SYSTEM_THEME = booleanPreferencesKey("use_system_theme")
        private val HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH = booleanPreferencesKey("has_requested_location_on_first_launch")

        // Default values
        private const val DEFAULT_USE_CELSIUS = false // Default to Fahrenheit
        private const val DEFAULT_USE_DARK_THEME = false
        private const val DEFAULT_USE_SYSTEM_THEME = true
        private const val DEFAULT_HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH = false
    }

    /**
     * Flow of last searched city name.
     *
     * Returns null if no city has been searched yet.
     */
    val lastSearchedCityFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[LAST_SEARCHED_CITY]
    }

    /**
     * Flow of saved cities list.
     *
     * Returns empty list if no cities are saved.
     */
    val savedCitiesFlow: Flow<List<String>> = context.dataStore.data.map { preferences ->
        preferences[SAVED_CITIES]?.toList() ?: emptyList()
    }

    /**
     * Flow of temperature unit preference.
     *
     * Returns true for Celsius, false for Fahrenheit.
     */
    val useCelsiusFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[USE_CELSIUS] ?: DEFAULT_USE_CELSIUS
    }

    /**
     * Flow of dark theme preference.
     */
    val useDarkThemeFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[USE_DARK_THEME] ?: DEFAULT_USE_DARK_THEME
    }

    /**
     * Flow of first launch location request status.
     *
     * Returns true if we've already requested location permission on first launch.
     */
    val hasRequestedLocationOnFirstLaunchFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH] ?: DEFAULT_HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH
    }

    /**
     * Flow of system theme preference.
     */
    val useSystemThemeFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[USE_SYSTEM_THEME] ?: DEFAULT_USE_SYSTEM_THEME
    }

    /**
     * Flow of search history (most recent 4 searches).
     */
    val searchHistoryFlow: Flow<List<String>> = context.dataStore.data.map { preferences ->
        preferences[SEARCH_HISTORY]?.toList() ?: emptyList()
    }

    /**
     * Save the last searched city name.
     *
     * @param cityName City name to save
     */
    suspend fun saveLastSearchedCity(cityName: String) {
        context.dataStore.edit { preferences ->
            preferences[LAST_SEARCHED_CITY] = cityName
        }
    }

    /**
     * Get the last searched city name (suspend function for one-time retrieval).
     *
     * @return Last searched city name, or null if none exists
     */
    suspend fun getLastSearchedCity(): String? {
        val preferences = context.dataStore.data.map { it[LAST_SEARCHED_CITY] }
        var result: String? = null
        preferences.collect { result = it }
        return result
    }

    /**
     * Save temperature unit preference.
     *
     * @param useCelsius True to use Celsius, false for Fahrenheit
     */
    suspend fun saveTemperatureUnit(useCelsius: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[USE_CELSIUS] = useCelsius
        }
    }

    /**
     * Toggle temperature unit between Celsius and Fahrenheit.
     */
    suspend fun toggleTemperatureUnit() {
        context.dataStore.edit { preferences ->
            val currentValue = preferences[USE_CELSIUS] ?: DEFAULT_USE_CELSIUS
            preferences[USE_CELSIUS] = !currentValue
        }
    }

    /**
     * Save theme preferences.
     *
     * @param useSystemTheme If true, follow system theme
     * @param useDarkTheme If useSystemTheme is false, this determines the theme
     */
    suspend fun saveThemePreference(useSystemTheme: Boolean, useDarkTheme: Boolean = false) {
        context.dataStore.edit { preferences ->
            preferences[USE_SYSTEM_THEME] = useSystemTheme
            if (!useSystemTheme) {
                preferences[USE_DARK_THEME] = useDarkTheme
            }
        }
    }

    /**
     * Add a city to the saved cities list.
     *
     * @param cityName City name to add
     */
    suspend fun addSavedCity(cityName: String) {
        context.dataStore.edit { preferences ->
            val currentCities = preferences[SAVED_CITIES]?.toMutableSet() ?: mutableSetOf()
            currentCities.add(cityName)
            preferences[SAVED_CITIES] = currentCities
        }
    }

    /**
     * Remove a city from the saved cities list.
     *
     * @param cityName City name to remove
     */
    suspend fun removeSavedCity(cityName: String) {
        context.dataStore.edit { preferences ->
            val currentCities = preferences[SAVED_CITIES]?.toMutableSet() ?: mutableSetOf()
            currentCities.remove(cityName)
            preferences[SAVED_CITIES] = currentCities
        }
    }

    /**
     * Get the list of saved cities (suspend function for one-time retrieval).
     *
     * @return List of saved city names
     */
    suspend fun getSavedCities(): List<String> {
        val preferences = context.dataStore.data.map { it[SAVED_CITIES]?.toList() ?: emptyList() }
        var result: List<String> = emptyList()
        preferences.collect { result = it }
        return result
    }

    /**
     * Clear all preferences (useful for testing or reset functionality).
     */
    suspend fun clearAll() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    /**
     * Clear only the last searched city.
     */
    suspend fun clearLastSearchedCity() {
        context.dataStore.edit { preferences ->
            preferences.remove(LAST_SEARCHED_CITY)
        }
    }

    /**
     * Clear all saved cities.
     */
    suspend fun clearSavedCities() {
        context.dataStore.edit { preferences ->
            preferences.remove(SAVED_CITIES)
        }
    }

    /**
     * Mark that we have requested location permission on first launch.
     *
     * This prevents the app from repeatedly asking for permission.
     */
    suspend fun setHasRequestedLocationOnFirstLaunch() {
        context.dataStore.edit { preferences ->
            preferences[HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH] = true
        }
    }

    /**
     * Check if we have already requested location on first launch.
     *
     * @return True if we've already requested, false otherwise
     */
    suspend fun hasRequestedLocationOnFirstLaunch(): Boolean {
        val preferences = context.dataStore.data.map {
            it[HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH] ?: DEFAULT_HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH
        }
        var result = DEFAULT_HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH
        preferences.collect { result = it }
        return result
    }

    /**
     * Add a search query to history.
     * Maintains most recent 4 searches, with newest first.
     *
     * @param query Search query to add
     */
    suspend fun addToSearchHistory(query: String) {
        if (query.isBlank()) return

        context.dataStore.edit { preferences ->
            val currentHistory = preferences[SEARCH_HISTORY]?.toMutableList() ?: mutableListOf()

            // Remove if already exists to avoid duplicates
            currentHistory.remove(query)

            // Add to beginning (most recent)
            currentHistory.add(0, query)

            // Keep only the 4 most recent
            val limitedHistory = currentHistory.take(4)

            preferences[SEARCH_HISTORY] = limitedHistory.toSet()
        }
    }

    /**
     * Get search history (most recent 4 searches).
     *
     * @return List of recent search queries, newest first
     */
    suspend fun getSearchHistory(): List<String> {
        val preferences = context.dataStore.data.map {
            it[SEARCH_HISTORY]?.toList() ?: emptyList()
        }
        var result: List<String> = emptyList()
        preferences.collect { result = it }
        return result
    }

    /**
     * Clear all search history.
     */
    suspend fun clearSearchHistory() {
        context.dataStore.edit { preferences ->
            preferences.remove(SEARCH_HISTORY)
        }
    }
}
