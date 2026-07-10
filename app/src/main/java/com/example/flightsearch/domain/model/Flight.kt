package com.example.flightsearch.domain.model

data class Flight(
    val id: String,
    val departureAirportId: Int,
    val arrivalAirportId: Int,
    val departureCode: String,
    val arrivalCode: String,
    val arrivalName: String,
    val flightNumber: String,
    val departureTime: String,
    val arrivalTime: String,
    val isFavorite: Boolean = false,
)
