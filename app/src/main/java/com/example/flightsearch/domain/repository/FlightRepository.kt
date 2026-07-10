package com.example.flightsearch.domain.repository

import com.example.flightsearch.domain.model.Airport
import com.example.flightsearch.domain.model.FavoriteFlight
import com.example.flightsearch.domain.model.Flight
import kotlinx.coroutines.flow.Flow

interface FlightRepository {

    fun searchAirports(query: String): Flow<List<Airport>>

    fun getFlightsFromAirport(departureCode: String): Flow<List<Flight>>

    fun getFavoriteFlights(): Flow<List<FavoriteFlight>>

    suspend fun addFavorite(departureCode: String, destinationCode: String)

    suspend fun removeFavorite(departureCode: String, destinationCode: String)

    suspend fun isFavorite(departureCode: String, destinationCode: String): Boolean

    fun getSavedSearchQuery(): Flow<String>

    suspend fun saveSearchQuery(query: String)
}
