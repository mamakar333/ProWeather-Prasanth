# ProWeather - Architecture Documentation

## Overview

ProWeather follows **Clean Architecture** principles combined with the **MVVM** (Model-View-ViewModel) pattern to create a maintainable, testable, and scalable Android application.

## Clean Architecture Layers

### 1. Presentation Layer (UI)

**Responsibility**: Display data and handle user interactions

**Components**:
- **Composables** (Views): Jetpack Compose UI components
- **ViewModels**: Manage UI state and handle user actions
- **UI State**: Sealed classes representing screen states

**Key Files**:
- `presentation/screens/WeatherScreen.kt` - Main screen
- `presentation/viewmodel/WeatherViewModel.kt` - State management
- `presentation/state/WeatherUiState.kt` - UI state definitions
- `presentation/components/` - Reusable UI components

**Data Flow**:
```
User Interaction → Composable → ViewModel → Use Case → Repository
                                    ↓
                                UI State
                                    ↓
                                Composable (Recomposition)
```

### 2. Domain Layer (Business Logic)

**Responsibility**: Contains business logic and domain models

**Components**:
- **Use Cases**: Single-responsibility business operations
- **Domain Models**: Pure Kotlin data classes (no Android dependencies)
- **Repository Interfaces**: Abstract data access

**Key Files**:
- `domain/model/` - Pure domain models (WeatherData, Temperature, etc.)
- `domain/usecase/` - Business logic operations
- `domain/repository/WeatherRepository.kt` - Data access contract

**Benefits**:
- ✅ No Android framework dependencies
- ✅ Easily testable
- ✅ Reusable across platforms (KMM ready)

### 3. Data Layer

**Responsibility**: Provide data from various sources

**Components**:
- **Repository Implementation**: Implements domain repository interfaces
- **Data Sources**: API, Local Storage, Location Services
- **DTOs**: Data Transfer Objects for API responses
- **Mappers**: Convert DTOs to domain models

**Key Files**:
- `data/repository/WeatherRepositoryImpl.kt` - Repository implementation
- `data/remote/` - Network layer (Retrofit, DTOs)
- `data/local/` - Local storage (DataStore)
- `data/location/` - Location services

## Dependency Rule

**Core Principle**: Dependencies only point inward

```
┌─────────────────────────────────────┐
│         Presentation Layer          │  ← Depends on Domain
│     (ViewModels, Composables)       │
└─────────────────────────────────────┘
              │
              ↓
┌─────────────────────────────────────┐
│          Domain Layer               │  ← Pure Kotlin
│    (Use Cases, Models, Interfaces)  │  ← No dependencies
└─────────────────────────────────────┘
              ↑
              │
┌─────────────────────────────────────┐
│           Data Layer                │  ← Depends on Domain
│   (Repository Impl, API, DataStore) │  ← Implements interfaces
└─────────────────────────────────────┘
```

## MVVM Pattern

### Model
- Domain models (`WeatherData`, `Temperature`, etc.)
- Repository implementations
- Data sources (API, DataStore, Location)

### View
- Jetpack Compose composables
- UI components
- No business logic
- Observes ViewModel state

### ViewModel
- `WeatherViewModel` - Manages UI state
- Coordinates between Use Cases
- Handles user actions
- Exposes StateFlow for reactive UI updates

## Dependency Injection (Hilt)

### Module Structure

**1. NetworkModule** (`di/NetworkModule.kt`)
- Provides Retrofit instance
- Provides OkHttpClient
- Provides WeatherApiService
- Provides Gson

**2. RepositoryModule** (`di/RepositoryModule.kt`)
- Binds WeatherRepository interface to implementation
- Uses `@Binds` for interface-to-implementation mapping

**3. LocationModule** (`di/LocationModule.kt`)
- Provides FusedLocationProviderClient
- Binds LocationProvider interface to implementation

### Scoping
- `@Singleton`: One instance per app lifecycle
  - Repository, API Service, DataStore, Location Provider
- `@ViewModelScoped`: One instance per ViewModel
  - Automatically managed by Hilt

## State Management

### UI State Pattern

**Sealed Class Approach**:
```kotlin
sealed class WeatherUiState {
    object Initial : WeatherUiState()
    object Loading : WeatherUiState()
    data class Success(val weatherData: WeatherData) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}
```

**Benefits**:
- ✅ Type-safe state representation
- ✅ Exhaustive when expressions
- ✅ Clear state transitions
- ✅ Prevents invalid states

### Reactive Streams

**StateFlow vs LiveData**:

We use **StateFlow** because:
- Better Compose integration
- Kotlin coroutines native
- More flexible operators
- Multiplatform ready

**Flow Usage**:
```kotlin
// ViewModel
private val _uiState = MutableStateFlow<WeatherUiState>(Initial)
val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

// Composable
val uiState by viewModel.uiState.collectAsState()
```

## Data Flow Example

### Fetching Weather by City

1. **User types city name in search bar**
   ```kotlin
   WeatherSearchBar(
       query = searchQuery,
       onSearch = { viewModel.searchWeatherByCity(query) }
   )
   ```

2. **ViewModel receives action**
   ```kotlin
   fun searchWeatherByCity(cityName: String) {
       viewModelScope.launch {
           getWeatherByCityUseCase(cityName).collect { result ->
               _uiState.value = when (result) {
                   is Loading -> WeatherUiState.Loading
                   is Success -> WeatherUiState.Success(result.data)
                   is Error -> WeatherUiState.Error(result.message)
               }
           }
       }
   }
   ```

3. **Use Case executes business logic**
   ```kotlin
   suspend operator fun invoke(cityName: String): Flow<NetworkResult<WeatherData>> {
       require(cityName.isNotBlank()) { "City name cannot be empty" }
       return repository.getWeatherByCity(cityName.trim())
   }
   ```

4. **Repository fetches from API**
   ```kotlin
   override suspend fun getWeatherByCity(cityName: String): Flow<NetworkResult<WeatherData>> = flow {
       emit(NetworkResult.Loading)
       val response = apiService.getWeatherByCity(cityName, apiKey)

       if (response.isSuccessful) {
           val weatherData = response.body()!!.toWeatherData()
           emit(NetworkResult.Success(weatherData))
       } else {
           emit(NetworkResult.Error(/* error message */))
       }
   }
   ```

5. **DTO Mapper converts to domain model**
   ```kotlin
   fun WeatherResponse.toWeatherData(): WeatherData {
       return WeatherData(
           location = Location(name, sys.country, coord.lat, coord.lon),
           temperature = Temperature(main.temp),
           // ... other mappings
       )
   }
   ```

6. **UI recomposes with new state**
   ```kotlin
   when (val state = uiState) {
       is Loading -> LoadingView()
       is Success -> WeatherCard(state.weatherData)
       is Error -> ErrorView(state.message)
   }
   ```

## Error Handling Strategy

### Layered Error Handling

**1. Network Layer** (Repository):
```kotlin
try {
    // API call
} catch (e: HttpException) {
    emit(NetworkResult.Error("Network error", e.code()))
} catch (e: IOException) {
    emit(NetworkResult.Error("No internet connection"))
} catch (e: Exception) {
    emit(NetworkResult.Error("Unexpected error: ${e.message}"))
}
```

**2. Domain Layer** (Use Cases):
```kotlin
require(cityName.isNotBlank()) { "City name cannot be empty" }
```

**3. Presentation Layer** (ViewModel):
```kotlin
when (result) {
    is Error -> _uiState.value = WeatherUiState.Error(result.message)
}
```

**4. UI Layer** (Composables):
```kotlin
is WeatherUiState.Error -> ErrorView(
    message = state.message,
    onRetry = { viewModel.refresh() }
)
```

## Testing Strategy

### Unit Tests

**What to Test**:
- ✅ ViewModels: State transitions, user actions
- ✅ Use Cases: Business logic validation
- ✅ Repository: API error handling, data mapping
- ✅ Utilities: Helper functions

**Mocking Strategy**:
```kotlin
@Before
fun setup() {
    // Mock dependencies
    getWeatherByCityUseCase = mock()

    // Configure mock behavior
    whenever(getWeatherByCityUseCase(any())).thenReturn(
        flow { emit(NetworkResult.Success(mockWeatherData)) }
    )

    // Create ViewModel with mocked dependencies
    viewModel = WeatherViewModel(getWeatherByCityUseCase, ...)
}
```

**Coroutine Testing**:
```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
}
```

## Performance Optimizations

### Compose Best Practices

1. **Stable Parameters**: Use `@Stable` and immutable data classes
2. **Remember Scoping**: Use `remember` for expensive computations
3. **Derivedstate Of**: Avoid unnecessary recompositions
4. **LazyColumn**: For scrollable lists (future forecast feature)

### Network Optimizations

1. **OkHttp Caching**: Configured cache size and interceptors
2. **Connection Pooling**: Reuse connections
3. **Timeout Configuration**: Reasonable timeouts (30 seconds)

### Memory Management

1. **ViewModelScope**: Automatic cancellation on ViewModel clear
2. **Flow Cancellation**: Flows are cold and cancel automatically
3. **Image Loading**: Coil handles caching and memory

## Security Considerations

### API Key Management

**Current Implementation**:
```kotlin
// BuildConfig from local.properties
buildConfigField("String", "WEATHER_API_KEY", "\"$apiKey\"")
```

**Best Practices**:
- ✅ Never commit API keys to version control
- ✅ Use `local.properties` (git-ignored)
- ✅ Provide clear setup instructions
- ⚠️ For production: Use backend proxy to hide API key

### Permissions

**Runtime Permission Handling**:
```kotlin
val locationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
) { permissions ->
    if (permissions[ACCESS_FINE_LOCATION] == true) {
        viewModel.fetchWeatherForCurrentLocation()
    }
}
```

**Graceful Degradation**:
- App works without location permission
- Clear user messaging
- Alternative search functionality

## Code Quality

### Documentation Standards

**KDoc for Public APIs**:
```kotlin
/**
 * Repository interface for weather data operations.
 *
 * This interface defines the contract for weather data retrieval,
 * abstracting the data source implementation details.
 *
 * @property weatherData Weather data to display
 */
```

**Inline Comments for Complex Logic**:
```kotlin
// Trim whitespace and validate input before API call
val trimmedCity = cityName.trim()
```

### Code Style

- Kotlin coding conventions
- Single Responsibility Principle
- DRY (Don't Repeat Yourself)
- KISS (Keep It Simple)
- Meaningful variable names
- Small, focused functions

## Future Architecture Improvements

### Planned Enhancements

1. **Room Database Layer**:
   ```
   Repository → [Remote Source, Local Source] → (Cache strategy)
   ```

2. **WorkManager for Background Sync**:
   - Periodic weather updates
   - Background location tracking
   - Cache refresh

3. **Multi-Module Architecture**:
   ```
   :app → :feature:weather → :core:network
                          → :core:database
                          → :core:common
   ```

4. **Kotlin Multiplatform**:
   - Share domain and data layers
   - Platform-specific UI (Android, iOS)

5. **Offline-First Architecture**:
   - Single source of truth (Database)
   - Network as secondary source
   - Sync strategies

## Conclusion

ProWeather demonstrates professional Android development with:
- ✅ Clean Architecture for separation of concerns
- ✅ MVVM for testable presentation logic
- ✅ Hilt for compile-safe dependency injection
- ✅ Reactive streams with Coroutines/Flow
- ✅ Modern Jetpack Compose UI
- ✅ Comprehensive error handling
- ✅ Testable design
- ✅ Production-ready code quality

The architecture is designed to be **scalable**, **maintainable**, and **testable** while following Android best practices and industry standards.
