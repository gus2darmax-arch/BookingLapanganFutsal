package com.example.bookinglapanganfutsal.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.bookinglapanganfutsal.data.entity.Booking
import com.example.bookinglapanganfutsal.data.entity.Lapangan

@Database(
    entities = [
        Booking::class,
        Lapangan::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bookingDao(): BookingDao

    abstract fun lapanganDao(): LapanganDao
}
