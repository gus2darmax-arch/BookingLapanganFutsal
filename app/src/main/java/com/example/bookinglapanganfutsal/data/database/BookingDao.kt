package com.example.bookinglapanganfutsal.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.bookinglapanganfutsal.data.entity.Booking
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {

    @Insert
    suspend fun insertBooking(booking: Booking)

    @Update
    suspend fun updateBooking(booking: Booking)

    @Delete
    suspend fun deleteBooking(booking: Booking)

    @Query("SELECT * FROM booking ORDER BY tanggal DESC, jamMulai ASC")
    fun getAllBooking(): Flow<List<Booking>>

    @Query("SELECT * FROM booking WHERE id = :id")
    suspend fun getBookingById(id: Int): Booking?

    @Query(
        """
        SELECT * FROM booking
        WHERE lapanganId = :lapanganId
        AND tanggal = :tanggal
        AND status = 'aktif'
        AND id != :excludeId
        """
    )
    suspend fun getActiveBookingsByLapanganAndDate(
        lapanganId: Int,
        tanggal: String,
        excludeId: Int = 0
    ): List<Booking>

    @Query("SELECT COUNT(*) FROM booking WHERE lapanganId = :lapanganId AND status = 'aktif'")
    suspend fun getActiveBookingCountByLapangan(lapanganId: Int): Int

    @Query(
        """
        SELECT * FROM booking
        WHERE lapanganId = :lapanganId
        AND status = 'aktif'
        AND tanggal >= :today
        ORDER BY tanggal ASC, jamMulai ASC
        """
    )
    fun getUpcomingBookingsByLapangan(lapanganId: Int, today: String): Flow<List<Booking>>

    @Query(
        """
        SELECT * FROM booking
        WHERE status = 'aktif'
        AND tanggal >= :today
        ORDER BY tanggal ASC, jamMulai ASC
        """
    )
    fun getUpcomingBookings(today: String): Flow<List<Booking>>
}
