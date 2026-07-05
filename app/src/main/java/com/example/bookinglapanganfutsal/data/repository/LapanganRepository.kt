package com.example.bookinglapanganfutsal.data.repository

import com.example.bookinglapanganfutsal.data.database.LapanganDao
import com.example.bookinglapanganfutsal.data.entity.Lapangan
import kotlinx.coroutines.flow.Flow

class LapanganRepository(
    private val lapanganDao: LapanganDao
) {

    val allLapangan: Flow<List<Lapangan>> = lapanganDao.getAllLapangan()

    suspend fun getLapanganById(id: Int): Lapangan? = lapanganDao.getLapanganById(id)

    suspend fun insertLapangan(lapangan: Lapangan) = lapanganDao.insertLapangan(lapangan)

    suspend fun updateLapangan(lapangan: Lapangan) = lapanganDao.updateLapangan(lapangan)

    suspend fun deleteLapangan(lapangan: Lapangan) = lapanganDao.deleteLapangan(lapangan)
}
