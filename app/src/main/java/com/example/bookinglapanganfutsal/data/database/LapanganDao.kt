package com.example.bookinglapanganfutsal.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.bookinglapanganfutsal.data.entity.Lapangan
import kotlinx.coroutines.flow.Flow

@Dao
interface LapanganDao {

    @Insert
    suspend fun insertLapangan(lapangan: Lapangan)

    @Update
    suspend fun updateLapangan(lapangan: Lapangan)

    @Delete
    suspend fun deleteLapangan(lapangan: Lapangan)

    @Query("SELECT * FROM lapangan ORDER BY namaLapangan ASC")
    fun getAllLapangan(): Flow<List<Lapangan>>

    @Query("SELECT * FROM lapangan WHERE id = :id")
    suspend fun getLapanganById(id: Int): Lapangan?

    @Query("SELECT COUNT(*) FROM lapangan")
    suspend fun getLapanganCount(): Int
}
