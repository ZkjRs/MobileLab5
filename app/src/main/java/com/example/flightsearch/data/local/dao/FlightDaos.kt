package com.example.flightsearch.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.flightsearch.data.local.entity.AirportEntity
import com.example.flightsearch.data.local.entity.FavoriteEntity
import com.example.flightsearch.data.local.entity.FlightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {

    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code LIKE '%' || :query || '%' COLLATE NOCASE
           OR name LIKE '%' || :query || '%' COLLATE NOCASE
        ORDER BY passengers DESC
        LIMIT 10
        """
    )
    fun searchAirports(query: String): Flow<List<AirportEntity>>

    @Query("SELECT * FROM airport WHERE iata_code = :iataCode LIMIT 1")
    suspend fun getAirportByCode(iataCode: String): AirportEntity?
}

@Dao
interface FlightDao {

    @Query(
        """
        SELECT
            dep.id AS departureAirportId,
            arr.id AS arrivalAirportId,
            dep.iata_code AS departure_code,
            arr.iata_code AS arrival_code,
            arr.name AS arrival_name,
            CASE
                WHEN fav.id IS NOT NULL THEN 1
                ELSE 0
            END AS is_favorite
        FROM airport dep
        CROSS JOIN airport arr
        LEFT JOIN favorite fav
            ON fav.departure_code = dep.iata_code
            AND fav.destination_code = arr.iata_code
        WHERE dep.iata_code = :departureCode
          AND arr.id != dep.id
        ORDER BY arr.passengers DESC
        """
    )
    fun getFlightsFromAirport(departureCode: String): Flow<List<FlightEntity>>
}

@Dao
interface FavoriteDao {

    @Query(
        """
        SELECT fav.* FROM favorite fav
        ORDER BY fav.id DESC
        """
    )
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Query(
        """
        SELECT
            fav.id,
            fav.departure_code,
            fav.destination_code,
            dep.name AS departure_name,
            arr.name AS destination_name
        FROM favorite fav
        INNER JOIN airport dep ON dep.iata_code = fav.departure_code
        INNER JOIN airport arr ON arr.iata_code = fav.destination_code
        ORDER BY fav.id DESC
        """
    )
    fun getFavoriteFlightsWithNames(): Flow<List<FavoriteWithNames>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query(
        """
        DELETE FROM favorite
        WHERE departure_code = :departureCode
          AND destination_code = :destinationCode
        """
    )
    suspend fun deleteFavorite(departureCode: String, destinationCode: String)

    @Query(
        """
        SELECT COUNT(*) > 0 FROM favorite
        WHERE departure_code = :departureCode
          AND destination_code = :destinationCode
        """
    )
    suspend fun isFavorite(departureCode: String, destinationCode: String): Boolean
}

data class FavoriteWithNames(
    val id: Int,
    @androidx.room.ColumnInfo(name = "departure_code")
    val departureCode: String,
    @androidx.room.ColumnInfo(name = "destination_code")
    val destinationCode: String,
    @androidx.room.ColumnInfo(name = "departure_name")
    val departureName: String,
    @androidx.room.ColumnInfo(name = "destination_name")
    val destinationName: String,
)
