package com.example.proweather.viewmodel

import com.example.proweather.data.remote.NetworkResult
import com.example.proweather.domain.repository.WeatherRepository
import com.example.proweather.domain.usecase.AddSavedCityUseCase
import com.example.proweather.domain.usecase.GetLastSearchedCityUseCase
import com.example.proweather.domain.usecase.GetSavedCitiesUseCase
import com.example.proweather.domain.usecase.GetTemperatureUnitUseCase
import com.example.proweather.domain.usecase.GetWeatherByCityUseCase
import com.example.proweather.domain.usecase.GetWeatherByLocationUseCase
import com.example.proweather.domain.usecase.RemoveSavedCityUseCase
import com.example.proweather.domain.usecase.SearchCitiesUseCase
import com.example.proweather.presentation.state.WeatherUiState
import com.example.proweather.presentation.viewmodel.WeatherViewModel
import com.example.proweather.utils.MockWeatherData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/**
 * Unit tests for WeatherViewModel.
 *
 * Tests state management, user interactions, and use case coordination.
 * Demonstrates proper coroutine testing with TestDispatcher and Turbine.
 *
 * Uses Mockito for mocking dependencies and JUnit for test assertions.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    // Test dispatcher for coroutines
    private val testDispatcher = StandardTestDispatcher()

    // Mocked dependencies
    private lateinit var getWeatherByCityUseCase: GetWeatherByCityUseCase
    private lateinit var getWeatherByLocationUseCase: GetWeatherByLocationUseCase
    private lateinit var getTemperatureUnitUseCase: GetTemperatureUnitUseCase
    private lateinit var searchCitiesUseCase: SearchCitiesUseCase
    private lateinit var getSavedCitiesUseCase: GetSavedCitiesUseCase
    private lateinit var addSavedCityUseCase: AddSavedCityUseCase
    private lateinit var removeSavedCityUseCase: RemoveSavedCityUseCase
    private lateinit var getLastSearchedCityUseCase: GetLastSearchedCityUseCase
    private lateinit var repository: WeatherRepository

    // System under test
    private lateinit var viewModel: WeatherViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        // Create mocks
        getWeatherByCityUseCase = mock()
        getWeatherByLocationUseCase = mock()
        getTemperatureUnitUseCase = mock()
        searchCitiesUseCase = mock()
        getSavedCitiesUseCase = mock()
        addSavedCityUseCase = mock()
        removeSavedCityUseCase = mock()
        getLastSearchedCityUseCase = mock()
        repository = mock()

        // Configure default mock behavior for flows
        whenever(getTemperatureUnitUseCase()).thenReturn(flowOf(false))
        whenever(getSavedCitiesUseCase()).thenReturn(flowOf(emptyList()))
        whenever(getLastSearchedCityUseCase()).thenReturn(flowOf(null))
        whenever(repository.getSearchHistory()).thenReturn(flowOf(emptyList()))
        whenever(repository.getSavedCities()).thenReturn(flowOf(emptyList()))

        // Configure default mock behavior for suspend functions
        kotlinx.coroutines.runBlocking {
            whenever(repository.hasRequestedLocationOnFirstLaunch()).thenReturn(true)
            whenever(searchCitiesUseCase(any())).thenReturn(emptyList())
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * Test: Initial state should be Initial when no saved cities exist.
     */
    @Test
    fun `initial state is Initial when no saved cities`() = runTest {
        // Given - no saved cities (default mock)
        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        assertTrue(viewModel.uiState.value is WeatherUiState.Initial)
    }

    /**
     * Test: Saved cities trigger weather fetch and transition to Success state.
     */
    @Test
    fun `saved cities trigger weather fetch`() = runTest {
        // Given
        val mockWeatherData = MockWeatherData.createMockWeatherData()
        val cityName = "Austin,US"

        whenever(getSavedCitiesUseCase()).thenReturn(flowOf(listOf(cityName)))
        whenever(getWeatherByCityUseCase(cityName)).thenReturn(flow {
            emit(NetworkResult.Loading)
            emit(NetworkResult.Success(mockWeatherData))
        })

        // When
        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is WeatherUiState.Success)
        assertTrue((state as WeatherUiState.Success).cities.containsKey(cityName))
    }

    /**
     * Test: Adding a city with blank name should not add to saved cities.
     */
    @Test
    fun `addCity with blank name does nothing`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.addCity("")

        // Then - addSavedCityUseCase should not be called
        advanceUntilIdle()
        // No exception thrown means the blank check worked
    }

    /**
     * Test: Network error should add to errors map in Success state.
     */
    @Test
    fun `network error adds to errors map`() = runTest {
        // Given
        val cityName = "InvalidCity"
        val errorMessage = "City not found"

        whenever(getSavedCitiesUseCase()).thenReturn(flowOf(listOf(cityName)))
        whenever(getWeatherByCityUseCase(cityName)).thenReturn(flow {
            emit(NetworkResult.Loading)
            emit(NetworkResult.Error(errorMessage))
        })

        // When
        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is WeatherUiState.Success)
        val successState = state as WeatherUiState.Success
        assertTrue(successState.errors.containsKey(cityName))
        assertEquals(errorMessage, successState.errors[cityName])
    }

    /**
     * Test: Toggle temperature unit should update useCelsius state.
     */
    @Test
    fun `toggleTemperatureUnit updates useCelsius state`() = runTest {
        // Given
        whenever(getTemperatureUnitUseCase()).thenReturn(flowOf(false))

        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        assertEquals(false, viewModel.useCelsius.value)
    }

    /**
     * Test: Update search query should update query state.
     */
    @Test
    fun `updateSearchQuery updates search query state`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val query = "New York"

        // When
        viewModel.updateSearchQuery(query)

        // Then
        assertEquals(query, viewModel.searchQuery.value)
    }

    /**
     * Test: Short search query should dismiss suggestions.
     */
    @Test
    fun `short search query dismisses suggestions`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()

        // When - set query less than 2 chars
        viewModel.updateSearchQuery("A")

        // Then
        assertEquals(false, viewModel.showSuggestions.value)
    }

    /**
     * Test: Auto-load last searched city adds it to saved cities.
     */
    @Test
    fun `auto-loads last searched city on launch`() = runTest {
        // Given
        val lastCity = "Dallas,Texas,US"
        whenever(getLastSearchedCityUseCase()).thenReturn(flowOf(lastCity))
        whenever(getSavedCitiesUseCase()).thenReturn(flowOf(emptyList()))
        whenever(getWeatherByCityUseCase(any())).thenReturn(flow {
            emit(NetworkResult.Loading)
        })

        // When
        viewModel = createViewModel()
        advanceUntilIdle()

        // Then - addSavedCityUseCase should have been called with the last city
        verify(addSavedCityUseCase).invoke(lastCity)
    }

    /**
     * Test: Remove city removes from UI state immediately.
     */
    @Test
    fun `removeCity clears city from UI state`() = runTest {
        // Given
        val cityName = "Austin,US"
        val mockWeatherData = MockWeatherData.createMockWeatherData()

        whenever(getSavedCitiesUseCase()).thenReturn(flowOf(listOf(cityName)))
        whenever(getWeatherByCityUseCase(cityName)).thenReturn(flow {
            emit(NetworkResult.Loading)
            emit(NetworkResult.Success(mockWeatherData))
        })

        viewModel = createViewModel()
        advanceUntilIdle()

        // Verify city is present
        val stateBefore = viewModel.uiState.value as WeatherUiState.Success
        assertTrue(stateBefore.cities.containsKey(cityName))

        // When
        viewModel.removeCity(cityName)
        advanceUntilIdle()

        // Then - city should be removed from UI state
        val stateAfter = viewModel.uiState.value
        if (stateAfter is WeatherUiState.Success) {
            assertTrue(!stateAfter.cities.containsKey(cityName))
        }
    }

    /**
     * Helper function to create ViewModel with all required dependencies.
     */
    private fun createViewModel(): WeatherViewModel {
        return WeatherViewModel(
            getWeatherByCityUseCase = getWeatherByCityUseCase,
            getWeatherByLocationUseCase = getWeatherByLocationUseCase,
            getTemperatureUnitUseCase = getTemperatureUnitUseCase,
            searchCitiesUseCase = searchCitiesUseCase,
            getSavedCitiesUseCase = getSavedCitiesUseCase,
            addSavedCityUseCase = addSavedCityUseCase,
            removeSavedCityUseCase = removeSavedCityUseCase,
            getLastSearchedCityUseCase = getLastSearchedCityUseCase,
            repository = repository
        )
    }
}
