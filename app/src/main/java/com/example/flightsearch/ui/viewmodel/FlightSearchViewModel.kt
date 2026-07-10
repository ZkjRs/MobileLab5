package com.example.flightsearch.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.flightsearch.domain.model.Airport
import com.example.flightsearch.domain.model.FavoriteFlight
import com.example.flightsearch.domain.model.Flight
import com.example.flightsearch.domain.repository.FlightRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FlightSearchUiState(
    val searchQuery: String = "",
    val selectedDepartureCode: String = "",
    val airportSuggestions: List<Airport> = emptyList(),
    val flights: List<Flight> = emptyList(),
    val favoriteFlights: List<FavoriteFlight> = emptyList(),
    val isLoading: Boolean = true,
    val isSearchingFlights: Boolean = false,
    val showSuggestions: Boolean = false,
    val errorMessage: String? = null,
    val isInitialized: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class FlightSearchViewModel(
    private val repository: FlightRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedDepartureCode = MutableStateFlow("")
    private val showSuggestions = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val isInitialized = MutableStateFlow(false)

    private val airportSuggestions = searchQuery
        .map { it.trim() }
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.length < 2) {
                flowOf(emptyList())
            } else {
                repository.searchAirports(query)
                    .catch { throwable ->
                        errorMessage.value = throwable.localizedMessage ?: "Ошибка поиска аэропортов"
                        emit(emptyList())
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val flights = selectedDepartureCode
        .flatMapLatest { departureCode ->
            if (departureCode.isBlank()) {
                flowOf(emptyList())
            } else {
                repository.getFlightsFromAirport(departureCode)
                    .catch { throwable ->
                        errorMessage.value = throwable.localizedMessage ?: "Ошибка загрузки рейсов"
                        emit(emptyList())
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val favoriteFlights = repository.getFavoriteFlights()
        .catch { throwable ->
            errorMessage.value = throwable.localizedMessage ?: "Ошибка загрузки избранного"
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val uiState: StateFlow<FlightSearchUiState> = combine(
        combine(
            searchQuery,
            selectedDepartureCode,
            airportSuggestions,
            flights,
            favoriteFlights,
        ) { query, departureCode, suggestions, flightList, favorites ->
            Triple(query, departureCode, Triple(suggestions, flightList, favorites))
        },
        combine(showSuggestions, errorMessage, isInitialized) { suggestionsVisible, error, initialized ->
            Triple(suggestionsVisible, error, initialized)
        },
    ) { searchData, uiFlags ->
        val (query, departureCode, lists) = searchData
        val (suggestions, flightList, favorites) = lists
        val (suggestionsVisible, error, initialized) = uiFlags

        FlightSearchUiState(
            searchQuery = query,
            selectedDepartureCode = departureCode,
            airportSuggestions = suggestions,
            flights = flightList,
            favoriteFlights = favorites,
            isLoading = !initialized,
            isSearchingFlights = departureCode.isNotBlank(),
            showSuggestions = suggestionsVisible && query.isNotBlank() && departureCode.isBlank(),
            errorMessage = error,
            isInitialized = initialized,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FlightSearchUiState(),
    )

    init {
        restoreSavedSearch()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
        showSuggestions.value = query.isNotBlank()
        if (query.isBlank()) {
            selectedDepartureCode.value = ""
            viewModelScope.launch {
                repository.saveSearchQuery("")
            }
        }
    }

    fun onAirportSelected(airport: Airport) {
        val displayText = "${airport.iataCode} — ${airport.name}"
        searchQuery.value = displayText
        selectedDepartureCode.value = airport.iataCode
        showSuggestions.value = false
        errorMessage.value = null
        viewModelScope.launch {
            repository.saveSearchQuery(airport.iataCode)
        }
    }

    fun onSearchClick() {
        val query = searchQuery.value.trim()
        if (query.isBlank()) {
            selectedDepartureCode.value = ""
            return
        }

        viewModelScope.launch {
            try {
                val iataCode = extractIataCode(query)
                val airports = repository.searchAirports(iataCode).first()
                val airport = airports.firstOrNull { it.iataCode.equals(iataCode, ignoreCase = true) }
                    ?: airports.firstOrNull()

                if (airport != null) {
                    onAirportSelected(airport)
                } else {
                    errorMessage.value = "Аэропорт не найден"
                    selectedDepartureCode.value = ""
                }
            } catch (exception: Exception) {
                errorMessage.value = exception.localizedMessage ?: "Ошибка поиска"
            }
        }
    }

    fun onClearSearch() {
        searchQuery.value = ""
        selectedDepartureCode.value = ""
        showSuggestions.value = false
        errorMessage.value = null
        viewModelScope.launch {
            repository.saveSearchQuery("")
        }
    }

    fun toggleFavorite(flight: Flight) {
        viewModelScope.launch {
            try {
                if (flight.isFavorite) {
                    repository.removeFavorite(flight.departureCode, flight.arrivalCode)
                } else {
                    repository.addFavorite(flight.departureCode, flight.arrivalCode)
                }
            } catch (exception: Exception) {
                errorMessage.value = exception.localizedMessage ?: "Ошибка сохранения избранного"
            }
        }
    }

    fun removeFavorite(favorite: FavoriteFlight) {
        viewModelScope.launch {
            try {
                repository.removeFavorite(favorite.departureCode, favorite.destinationCode)
            } catch (exception: Exception) {
                errorMessage.value = exception.localizedMessage ?: "Ошибка удаления избранного"
            }
        }
    }

    fun dismissError() {
        errorMessage.value = null
    }

    private fun restoreSavedSearch() {
        viewModelScope.launch {
            try {
                val savedQuery = repository.getSavedSearchQuery().first()
                if (savedQuery.isNotBlank()) {
                    val airports = repository.searchAirports(savedQuery).first()
                    val airport = airports.firstOrNull { it.iataCode.equals(savedQuery, ignoreCase = true) }
                        ?: airports.firstOrNull()

                    if (airport != null) {
                        searchQuery.value = "${airport.iataCode} — ${airport.name}"
                        selectedDepartureCode.value = airport.iataCode
                    } else {
                        searchQuery.value = savedQuery
                    }
                    showSuggestions.value = false
                }
            } catch (exception: Exception) {
                errorMessage.value = exception.localizedMessage ?: "Ошибка восстановления состояния"
            } finally {
                isInitialized.value = true
            }
        }
    }

    private fun extractIataCode(query: String): String {
        val codePart = query.substringBefore("—").trim()
        return if (codePart.length == 3 && codePart.all { it.isLetter() }) {
            codePart.uppercase()
        } else {
            query
        }
    }

    class Factory(
        private val repository: FlightRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FlightSearchViewModel::class.java)) {
                return FlightSearchViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
