package com.example.flightsearch.data.local.entity

import androidx.room.ColumnInfo

/**
 * Результат SQL-запроса: каждый аэропорт имеет рейсы во все остальные аэропорты.
 */
data class FlightEntity(
    val departureAirportId: Int,
    val arrivalAirportId: Int,
    @ColumnInfo(name = "departure_code")
    val departureCode: String,
    @ColumnInfo(name = "arrival_code")
    val arrivalCode: String,
    @ColumnInfo(name = "arrival_name")
    val arrivalName: String,
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean,
)
