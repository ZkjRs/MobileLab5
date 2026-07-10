package com.example.flightsearch.data.mapper

import com.example.flightsearch.data.local.dao.FavoriteWithNames
import com.example.flightsearch.data.local.entity.AirportEntity
import com.example.flightsearch.data.local.entity.FlightEntity
import com.example.flightsearch.domain.model.Airport
import com.example.flightsearch.domain.model.FavoriteFlight
import com.example.flightsearch.domain.model.Flight

fun AirportEntity.toDomain(): Airport = Airport(
    id = id,
    iataCode = iataCode,
    name = name,
    passengers = passengers,
)

fun FlightEntity.toDomain(): Flight {
    val flightNumber = buildFlightNumber(departureCode, arrivalCode)
    val (departureTime, arrivalTime) = buildFlightTimes(departureAirportId, arrivalAirportId)
    return Flight(
        id = "${departureCode}-${arrivalCode}",
        departureAirportId = departureAirportId,
        arrivalAirportId = arrivalAirportId,
        departureCode = departureCode,
        arrivalCode = arrivalCode,
        arrivalName = arrivalName,
        flightNumber = flightNumber,
        departureTime = departureTime,
        arrivalTime = arrivalTime,
        isFavorite = isFavorite,
    )
}

fun FavoriteWithNames.toDomain(): FavoriteFlight = FavoriteFlight(
    id = id,
    departureCode = departureCode,
    destinationCode = destinationCode,
    departureName = departureName,
    destinationName = destinationName,
)

private fun buildFlightNumber(departureCode: String, arrivalCode: String): String {
    val numericPart = ((departureCode[0].code + arrivalCode[0].code) % 900) + 100
    return "FS$numericPart"
}

private fun buildFlightTimes(departureId: Int, arrivalId: Int): Pair<String, String> {
    val departureHour = (6 + (departureId * 3) % 14)
    val durationHours = 1 + (arrivalId % 5)
    val arrivalHour = (departureHour + durationHours) % 24
    val departureMinutes = (departureId * 7) % 60
    val arrivalMinutes = (arrivalId * 11) % 60
    return formatTime(departureHour, departureMinutes) to formatTime(arrivalHour, arrivalMinutes)
}

private fun formatTime(hour: Int, minute: Int): String {
    return "%02d:%02d".format(hour, minute)
}
