package com.example.flightsearch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.flightsearch.data.local.database.FlightDatabase
import com.example.flightsearch.data.preferences.UserPreferencesDataSource
import com.example.flightsearch.data.repository.FlightRepositoryImpl
import com.example.flightsearch.ui.screens.FlightSearchScreen
import com.example.flightsearch.ui.theme.FlightSearchTheme
import com.example.flightsearch.ui.viewmodel.FlightSearchViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: FlightSearchViewModel by viewModels {
        val database = FlightDatabase.getInstance(applicationContext)
        val repository = FlightRepositoryImpl(
            airportDao = database.airportDao(),
            flightDao = database.flightDao(),
            favoriteDao = database.favoriteDao(),
            preferencesDataSource = UserPreferencesDataSource(applicationContext),
        )
        FlightSearchViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlightSearchTheme {
                val uiState by viewModel.uiState.collectAsState()

                FlightSearchScreen(
                    uiState = uiState,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onAirportSelected = viewModel::onAirportSelected,
                    onSearchClick = viewModel::onSearchClick,
                    onClearSearch = viewModel::onClearSearch,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onRemoveFavorite = viewModel::removeFavorite,
                    onDismissError = viewModel::dismissError,
                )
            }
        }
    }
}
