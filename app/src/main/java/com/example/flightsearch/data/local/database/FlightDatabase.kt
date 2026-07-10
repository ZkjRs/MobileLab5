package com.example.flightsearch.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.flightsearch.data.local.dao.AirportDao
import com.example.flightsearch.data.local.dao.FavoriteDao
import com.example.flightsearch.data.local.dao.FlightDao
import com.example.flightsearch.data.local.entity.AirportEntity
import com.example.flightsearch.data.local.entity.FavoriteEntity

@Database(
    entities = [
        AirportEntity::class,
        FavoriteEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class FlightDatabase : RoomDatabase() {

    abstract fun airportDao(): AirportDao

    abstract fun flightDao(): FlightDao

    abstract fun favoriteDao(): FavoriteDao

    companion object {
        private const val DATABASE_NAME = "flight_search.db"

        @Volatile
        private var instance: FlightDatabase? = null

        fun getInstance(context: Context): FlightDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): FlightDatabase {
            return Room.databaseBuilder(
                context,
                FlightDatabase::class.java,
                DATABASE_NAME,
            )
                .createFromAsset("flight_search.db")
                .build()
        }
    }
}
