package com.example.flightsearch.data.repository

import com.example.flightsearch.data.local.dao.AirportDao
import com.example.flightsearch.data.local.dao.FavoriteDao
import com.example.flightsearch.data.local.dao.FlightDao
import com.example.flightsearch.data.local.entity.FavoriteEntity
import com.example.flightsearch.data.mapper.toDomain
import com.example.flightsearch.data.preferences.UserPreferencesDataSource
import com.example.flightsearch.domain.model.Airport
import com.example.flightsearch.domain.model.FavoriteFlight
import com.example.flightsearch.domain.model.Flight
import com.example.flightsearch.domain.repository.FlightRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FlightRepositoryImpl(
    private val airportDao: AirportDao,
    private val flightDao: FlightDao,
    private val favoriteDao: FavoriteDao,
    private val preferencesDataSource: UserPreferencesDataSource,
) : FlightRepository {

    override fun searchAirports(query: String): Flow<List<Airport>> {
        return airportDao.searchAirports(query.trim()).map { airports ->
            airports.map { it.toDomain() }
        }
    }

    override fun getFlightsFromAirport(departureCode: String): Flow<List<Flight>> {
        return flightDao.getFlightsFromAirport(departureCode).map { flights ->
            flights.map { it.toDomain() }
        }
    }

    override fun getFavoriteFlights(): Flow<List<FavoriteFlight>> {
        return favoriteDao.getFavoriteFlightsWithNames().map { favorites ->
            favorites.map { it.toDomain() }
        }
    }

    override suspend fun addFavorite(departureCode: String, destinationCode: String) {
        favoriteDao.insertFavorite(
            FavoriteEntity(
                departureCode = departureCode,
                destinationCode = destinationCode,
            ),
        )
    }

    override suspend fun removeFavorite(departureCode: String, destinationCode: String) {
        favoriteDao.deleteFavorite(departureCode, destinationCode)
    }

    override suspend fun isFavorite(departureCode: String, destinationCode: String): Boolean {
        return favoriteDao.isFavorite(departureCode, destinationCode)
    }

    override fun getSavedSearchQuery(): Flow<String> {
        return preferencesDataSource.searchQuery
    }

    override suspend fun saveSearchQuery(query: String) {
        preferencesDataSource.saveSearchQuery(query)
    }
}
