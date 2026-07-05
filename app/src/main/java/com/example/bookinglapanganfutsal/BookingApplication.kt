package com.example.bookinglapanganfutsal

import android.app.Application
import com.example.bookinglapanganfutsal.data.database.DatabaseProvider
import com.example.bookinglapanganfutsal.data.entity.Lapangan
import com.example.bookinglapanganfutsal.data.repository.BookingRepository
import com.example.bookinglapanganfutsal.data.repository.LapanganRepository
import com.example.bookinglapanganfutsal.data.repository.ProfileRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BookingApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { DatabaseProvider.getDatabase(this) }

    val lapanganRepository by lazy {
        LapanganRepository(database.lapanganDao())
    }

    val bookingRepository by lazy {
        BookingRepository(database.bookingDao(), database.lapanganDao())
    }

    val profileRepository by lazy {
        ProfileRepository(this)
    }

    override fun onCreate() {
        super.onCreate()
        seedDefaultLapangan()
    }

    private fun seedDefaultLapangan() {
        applicationScope.launch {
            val defaults = listOf(
                Lapangan(namaLapangan = "Lapangan A", hargaPerJam = 150_000, keterangan = "Rumput sintetis"),
                Lapangan(namaLapangan = "Lapangan B", hargaPerJam = 120_000, keterangan = "Indoor"),
                Lapangan(namaLapangan = "Lapangan C", hargaPerJam = 100_000, keterangan = "Outdoor"),
                Lapangan(namaLapangan = "Lapangan D", hargaPerJam = 130_000, keterangan = "Standar")
            )
            if (database.lapanganDao().getLapanganCount() == 0) {
                defaults.forEach { database.lapanganDao().insertLapangan(it) }
            }
        }
    }
}
