package com.example.bookinglapanganfutsal.data.repository

import com.example.bookinglapanganfutsal.data.database.BookingDao
import com.example.bookinglapanganfutsal.data.database.LapanganDao
import com.example.bookinglapanganfutsal.data.entity.Booking
import com.example.bookinglapanganfutsal.data.entity.Lapangan
import com.example.bookinglapanganfutsal.ui.util.DateTimeFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class BookingWithLapangan(
    val booking: Booking,
    val lapangan: Lapangan?
)

class BookingRepository(
    private val bookingDao: BookingDao,
    private val lapanganDao: LapanganDao
) {

    val allBookings: Flow<List<Booking>> = bookingDao.getAllBooking()

    val allLapangan: Flow<List<Lapangan>> = lapanganDao.getAllLapangan()

    val allBookingsWithLapangan: Flow<List<BookingWithLapangan>> = combine(
        bookingDao.getAllBooking(),
        lapanganDao.getAllLapangan()
    ) { bookings, lapanganList ->
        mapBookingsWithLapangan(bookings, lapanganList)
    }

    val upcomingBookingsWithLapangan: Flow<List<BookingWithLapangan>> = combine(
        bookingDao.getUpcomingBookings(DateTimeFormatter.formatTodayForStorage()),
        lapanganDao.getAllLapangan()
    ) { bookings, lapanganList ->
        mapBookingsWithLapangan(bookings, lapanganList)
    }

    fun getBookingsByLapangan(lapanganId: Int): Flow<List<BookingWithLapangan>> = combine(
        bookingDao.getUpcomingBookingsByLapangan(lapanganId, DateTimeFormatter.formatTodayForStorage()),
        lapanganDao.getAllLapangan()
    ) { bookings, lapanganList ->
        mapBookingsWithLapangan(bookings, lapanganList)
    }

    val historyBookingsWithLapangan: Flow<List<BookingWithLapangan>> = allBookingsWithLapangan.map { list ->
        list.filter { item ->
            item.booking.status == Booking.STATUS_BATAL ||
                DateTimeFormatter.isPastBooking(item.booking.tanggal, item.booking.jamSelesai)
        }.sortedByDescending { "${it.booking.tanggal} ${it.booking.jamMulai}" }
    }

    val activeBookingsWithLapangan: Flow<List<BookingWithLapangan>> = allBookingsWithLapangan.map { list ->
        list.filter { item ->
            item.booking.status == Booking.STATUS_AKTIF &&
                !DateTimeFormatter.isPastBooking(item.booking.tanggal, item.booking.jamSelesai)
        }.sortedBy { "${it.booking.tanggal} ${it.booking.jamMulai}" }
    }

    private fun mapBookingsWithLapangan(
        bookings: List<Booking>,
        lapanganList: List<Lapangan>
    ): List<BookingWithLapangan> {
        val lapanganMap = lapanganList.associateBy { it.id }
        return bookings.map { booking ->
            BookingWithLapangan(
                booking = booking,
                lapangan = lapanganMap[booking.lapanganId]
            )
        }
    }

    suspend fun getBookingById(id: Int): Booking? = bookingDao.getBookingById(id)

    suspend fun insertBooking(booking: Booking): Result<Unit> {
        val validationError = validateBooking(booking)
        if (validationError != null) return Result.failure(IllegalArgumentException(validationError))
        if (isSlotConflict(
                lapanganId = booking.lapanganId,
                tanggal = booking.tanggal,
                jamMulai = booking.jamMulai,
                jamSelesai = booking.jamSelesai
            )
        ) {
            return Result.failure(IllegalStateException("Jadwal bentrok, pilih waktu lain"))
        }
        bookingDao.insertBooking(booking)
        return Result.success(Unit)
    }

    suspend fun updateBooking(booking: Booking): Result<Unit> {
        val validationError = validateBooking(booking)
        if (validationError != null) return Result.failure(IllegalArgumentException(validationError))
        if (isSlotConflict(
                lapanganId = booking.lapanganId,
                tanggal = booking.tanggal,
                jamMulai = booking.jamMulai,
                jamSelesai = booking.jamSelesai,
                excludeId = booking.id
            )
        ) {
            return Result.failure(IllegalStateException("Jadwal bentrok, pilih waktu lain"))
        }
        bookingDao.updateBooking(booking)
        return Result.success(Unit)
    }

    suspend fun cancelBooking(booking: Booking) {
        bookingDao.updateBooking(booking.copy(status = Booking.STATUS_BATAL))
    }

    suspend fun deleteBooking(booking: Booking) = bookingDao.deleteBooking(booking)

    suspend fun getActiveBookingCountByLapangan(lapanganId: Int): Int {
        return bookingDao.getActiveBookingCountByLapangan(lapanganId)
    }

    suspend fun getTodayBookingForLapangan(lapanganId: Int): Booking? {
        val today = DateTimeFormatter.formatTodayForStorage()
        return bookingDao.getActiveBookingsByLapanganAndDate(lapanganId, today)
            .sortedBy { it.jamMulai }
            .firstOrNull()
    }

    suspend fun isSlotConflict(
        lapanganId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        excludeId: Int = 0
    ): Boolean {
        val existingBookings = bookingDao.getActiveBookingsByLapanganAndDate(
            lapanganId = lapanganId,
            tanggal = tanggal,
            excludeId = excludeId
        )
        return existingBookings.any { existing ->
            timesOverlap(jamMulai, jamSelesai, existing.jamMulai, existing.jamSelesai)
        }
    }

    private fun validateBooking(booking: Booking): String? {
        if (booking.namaPemesan.isBlank()) return "Nama pemesan wajib diisi"
        if (booking.lapanganId == 0) return "Pilih lapangan terlebih dahulu"
        if (booking.tanggal.isBlank()) return "Tanggal wajib diisi"
        if (booking.jamMulai.isBlank() || booking.jamSelesai.isBlank()) {
            return "Jam mulai dan jam selesai wajib diisi"
        }
        if (booking.jamMulai >= booking.jamSelesai) {
            return "Jam selesai harus setelah jam mulai"
        }
        return null
    }

    private fun timesOverlap(
        startA: String,
        endA: String,
        startB: String,
        endB: String
    ): Boolean {
        return startA < endB && startB < endA
    }
}
