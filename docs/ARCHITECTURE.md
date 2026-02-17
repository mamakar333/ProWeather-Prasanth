# ProWeather - Architecture

## Overview

ProWeather uses Clean Architecture with MVVM. The idea is to keep business logic separate from Android framework stuff, making things easier to test and maintain.

## Layers

### Presentation (UI)
- Jetpack Compose screens and components
- `WeatherViewModel` manages all UI state via StateFlow
- Sealed class `WeatherUiState` represents screen states (Initial, Loading, Success, Error)

Key files:
- `presentation/screens/WeatherScreen.kt` - main screen
- `presentation/viewmodel/WeatherViewModel.kt` - state management
- `presentation/components/` - reusable cards, search bar, etc.

### Domain (Business Logic)
- Use cases like `GetWeatherByCityUseCase`, `AddSavedCityUseCase`, etc.
- Pure Kotlin models - no Android dependencies
- Repository interface defined here, implemented in the data layer

### Data
- `WeatherRepositoryImpl` - implements the domain repository interface
- Retrofit + OkHttp for API calls to OpenWeatherMap
- DataStore for persisting saved cities, preferences, search history
- Location services via FusedLocationProviderClient

## Dependency Injection

Using Hilt with three modules:
- **NetworkModule** - Retrofit, OkHttp, Gson, API service
- **RepositoryModule** - binds repository interface to implementation
- **LocationModule** - FusedLocationProviderClient, location provider

## State Management

The ViewModel exposes StateFlow for reactive UI updates. The main `uiState` is a sealed class:

```kotlin
sealed class WeatherUiState {
    object Initial : WeatherUiState()
    object Loading : WeatherUiState()
    data class Success(...) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}
```

Each city card can independently be in a loading, error, or success state. Error cards are dismissible, loading cards show a shimmer placeholder.

## Notable Implementation Details

**Smart fetching**: When a new city is added, we only fetch weather for that city instead of refetching all of them. This prevents the existing cards from flickering.

**Debounced search**: Search input is debounced by 300ms using Flow operators to avoid hammering the geocoding API on every keystroke.

**City key format**: Cities are stored as `"CityName,State,Country"` (e.g. `"Dallas,Texas,US"`) to disambiguate cities with the same name.

**Immediate state updates on delete**: When dismissing an error card, we update the UI state immediately rather than waiting for the DataStore flow to propagate back. This makes the dismiss feel instant.

## Error Handling

Errors are handled at each layer:
- Network layer catches HTTP errors and IOExceptions
- Use cases validate input
- ViewModel maps errors to UI state
- UI shows per-city error cards or full-screen error views

## API Key

The OpenWeatherMap API key is stored in `local.properties` (git-ignored) and injected via BuildConfig. Don't commit it to version control.

## Testing

- ViewModel tests cover state transitions and the smart fetching logic
- Repository tests mock API responses
- Uses StandardTestDispatcher for coroutine testing
