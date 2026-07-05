package com.example.bookinglapanganfutsal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookinglapanganfutsal.data.entity.Booking
import com.example.bookinglapanganfutsal.data.entity.Lapangan
import com.example.bookinglapanganfutsal.data.repository.BookingRepository
import com.example.bookinglapanganfutsal.data.repository.BookingWithLapangan
import com.example.bookinglapanganfutsal.ui.components.CourtStatus
import com.example.bookinglapanganfutsal.ui.util.DateTimeFormatter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookingViewModel(
    private val repository: BookingRepository
) : ViewModel() {

    val bookingList: StateFlow<List<BookingWithLapangan>> = repository.allBookingsWithLapangan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activeBookings: StateFlow<List<BookingWithLapangan>> = repository.activeBookingsWithLapangan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val historyBookings: StateFlow<List<BookingWithLapangan>> = repository.historyBookingsWithLapangan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val lapanganList: StateFlow<List<Lapangan>> = repository.allLapangan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val courtStatuses: StateFlow<List<CourtStatus>> = combine(
        repository.allLapangan,
        repository.activeBookingsWithLapangan
    ) { lapanganList, bookings ->
        val today = DateTimeFormatter.formatTodayForStorage()
        lapanganList.map { lapangan ->
            val todayBooking = bookings
                .filter { it.booking.lapanganId == lapangan.id && it.booking.tanggal == today }
                .minByOrNull { it.booking.jamMulai }

            if (todayBooking != null) {
                CourtStatus(
                    lapanganId = lapangan.id,
                    namaLapangan = lapangan.namaLapangan,
                    isOccupied = true,
                    timeRange = "${todayBooking.booking.jamMulai}-${todayBooking.booking.jamSelesai}"
                )
            } else {
                CourtStatus(
                    lapanganId = lapangan.id,
                    namaLapangan = lapangan.namaLapangan,
                    isOccupied = false
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var uiMessage: String? = null
        private set

    var uiError: String? = null
        private set

    fun saveBooking(booking: Booking, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = if (booking.id == 0) {
                repository.insertBooking(booking)
            } else {
                repository.updateBooking(booking)
            }

            result.fold(
                onSuccess = {
                    uiMessage = if (booking.id == 0) {
                        "Booking berhasil ditambahkan"
                    } else {
                        "Booking berhasil diperbarui"
                    }
                    uiError = null
                    onSuccess()
                },
                onFailure = { error ->
                    uiError = error.message ?: "Gagal menyimpan booking"
                }
            )
        }
    }

    fun cancelBooking(booking: Booking, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.cancelBooking(booking)
            uiMessage = "Booking berhasil dibatalkan"
            uiError = null
            onSuccess()
        }
    }

    fun deleteBooking(booking: Booking, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.deleteBooking(booking)
            uiMessage = "Booking berhasil dihapus"
            onSuccess()
        }
    }

    suspend fun getBookingById(id: Int): Booking? = repository.getBookingById(id)

    fun clearMessages() {
        uiMessage = null
        uiError = null
    }
}

class BookingViewModelFactory(
    private val repository: BookingRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookingViewModel::class.java)) {
            return BookingViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
