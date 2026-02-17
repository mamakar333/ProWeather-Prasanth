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
 * DataStore wrapper for persisting user preferences and saved cities.
 */
@Singleton
class WeatherPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
            name = "weather_preferences"
        )

        private val LAST_SEARCHED_CITY = stringPreferencesKey("last_searched_city")
        private val SAVED_CITIES = stringSetPreferencesKey("saved_cities")
        private val SEARCH_HISTORY = stringSetPreferencesKey("search_history")
        private val USE_CELSIUS = booleanPreferencesKey("use_celsius")
        private val USE_DARK_THEME = booleanPreferencesKey("use_dark_theme")
        private val USE_SYSTEM_THEME = booleanPreferencesKey("use_system_theme")
        private val HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH = booleanPreferencesKey("has_requested_location_on_first_launch")

        private const val DEFAULT_USE_CELSIUS = false
        private const val DEFAULT_USE_DARK_THEME = false
        private const val DEFAULT_USE_SYSTEM_THEME = true
        private const val DEFAULT_HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH = false
    }

    val lastSearchedCityFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[LAST_SEARCHED_CITY]
    }

    val savedCitiesFlow: Flow<List<String>> = context.dataStore.data.map { preferences ->
        preferences[SAVED_CITIES]?.toList() ?: emptyList()
    }

    val useCelsiusFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[USE_CELSIUS] ?: DEFAULT_USE_CELSIUS
    }

    val useDarkThemeFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[USE_DARK_THEME] ?: DEFAULT_USE_DARK_THEME
    }

    val hasRequestedLocationOnFirstLaunchFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH] ?: DEFAULT_HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH
    }

    val useSystemThemeFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[USE_SYSTEM_THEME] ?: DEFAULT_USE_SYSTEM_THEME
    }

    val searchHistoryFlow: Flow<List<String>> = context.dataStore.data.map { preferences ->
        preferences[SEARCH_HISTORY]?.toList() ?: emptyList()
    }

    suspend fun saveLastSearchedCity(cityName: String) {
        context.dataStore.edit { preferences ->
            preferences[LAST_SEARCHED_CITY] = cityName
        }
    }

    suspend fun getLastSearchedCity(): String? {
        val preferences = context.dataStore.data.map { it[LAST_SEARCHED_CITY] }
        var result: String? = null
        preferences.collect { result = it }
        return result
    }

    suspend fun saveTemperatureUnit(useCelsius: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[USE_CELSIUS] = useCelsius
        }
    }

    suspend fun toggleTemperatureUnit() {
        context.dataStore.edit { preferences ->
            val currentValue = preferences[USE_CELSIUS] ?: DEFAULT_USE_CELSIUS
            preferences[USE_CELSIUS] = !currentValue
        }
    }

    suspend fun saveThemePreference(useSystemTheme: Boolean, useDarkTheme: Boolean = false) {
        context.dataStore.edit { preferences ->
            preferences[USE_SYSTEM_THEME] = useSystemTheme
            if (!useSystemTheme) {
                preferences[USE_DARK_THEME] = useDarkTheme
            }
        }
    }

    suspend fun addSavedCity(cityName: String) {
        context.dataStore.edit { preferences ->
            val currentCities = preferences[SAVED_CITIES]?.toMutableSet() ?: mutableSetOf()
            currentCities.add(cityName)
            preferences[SAVED_CITIES] = currentCities
        }
    }

    suspend fun removeSavedCity(cityName: String) {
        context.dataStore.edit { preferences ->
            val currentCities = preferences[SAVED_CITIES]?.toMutableSet() ?: mutableSetOf()
            currentCities.remove(cityName)
            preferences[SAVED_CITIES] = currentCities
        }
    }

    suspend fun getSavedCities(): List<String> {
        val preferences = context.dataStore.data.map { it[SAVED_CITIES]?.toList() ?: emptyList() }
        var result: List<String> = emptyList()
        preferences.collect { result = it }
        return result
    }

    suspend fun clearAll() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    suspend fun clearLastSearchedCity() {
        context.dataStore.edit { preferences ->
            preferences.remove(LAST_SEARCHED_CITY)
        }
    }

    suspend fun clearSavedCities() {
        context.dataStore.edit { preferences ->
            preferences.remove(SAVED_CITIES)
        }
    }

    // Prevents repeated location permission prompts after first launch
    suspend fun setHasRequestedLocationOnFirstLaunch() {
        context.dataStore.edit { preferences ->
            preferences[HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH] = true
        }
    }

    suspend fun hasRequestedLocationOnFirstLaunch(): Boolean {
        val preferences = context.dataStore.data.map {
            it[HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH] ?: DEFAULT_HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH
        }
        var result = DEFAULT_HAS_REQUESTED_LOCATION_ON_FIRST_LAUNCH
        preferences.collect { result = it }
        return result
    }

    // Keeps the 4 most recent searches, newest first
    suspend fun addToSearchHistory(query: String) {
        if (query.isBlank()) return

        context.dataStore.edit { preferences ->
            val currentHistory = preferences[SEARCH_HISTORY]?.toMutableList() ?: mutableListOf()
            currentHistory.remove(query)
            currentHistory.add(0, query)
            val limitedHistory = currentHistory.take(4)
            preferences[SEARCH_HISTORY] = limitedHistory.toSet()
        }
    }

    suspend fun getSearchHistory(): List<String> {
        val preferences = context.dataStore.data.map {
            it[SEARCH_HISTORY]?.toList() ?: emptyList()
        }
        var result: List<String> = emptyList()
        preferences.collect { result = it }
        return result
    }

    suspend fun clearSearchHistory() {
        context.dataStore.edit { preferences ->
            preferences.remove(SEARCH_HISTORY)
        }
    }
}
