package com.example.bookinglapanganfutsal.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookinglapanganfutsal.ui.components.BookingListItem
import com.example.bookinglapanganfutsal.ui.components.EmptyState
import com.example.bookinglapanganfutsal.ui.theme.StatusOccupied
import com.example.bookinglapanganfutsal.ui.util.DateTimeFormatter
import com.example.bookinglapanganfutsal.ui.viewmodel.BookingViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth

@Composable
fun LapanganDetailScreen(
    lapanganId: Int,
    bookingViewModel: BookingViewModel,
    onBookingClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lapanganList by bookingViewModel.lapanganList.collectAsState()
    val activeBookings by bookingViewModel.activeBookings.collectAsState()
    val lapangan = lapanganList.find { it.id == lapanganId }

    val todayBooking = activeBookings
        .filter { it.booking.lapanganId == lapanganId }
        .filter { it.booking.tanggal == DateTimeFormatter.formatTodayForStorage() }
        .minByOrNull { it.booking.jamMulai }

    val lapanganBookings = activeBookings
        .filter { it.booking.lapanganId == lapanganId }
        .sortedBy { "${it.booking.tanggal} ${it.booking.jamMulai}" }

    val isOccupied = todayBooking != null &&
        DateTimeFormatter.isCurrentlyOccupied(
            todayBooking.booking.tanggal,
            todayBooking.booking.jamMulai,
            todayBooking.booking.jamSelesai
        )

    val remainingText = todayBooking?.let {
        DateTimeFormatter.getRemainingTimeText(it.booking.tanggal, it.booking.jamSelesai)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Status: ${if (todayBooking != null) "Terisi" else "Tersedia"}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (todayBooking != null) StatusOccupied else MaterialTheme.colorScheme.primary
                    )
                    if (todayBooking != null) {
                        Text(
                            text = "Nama Pemesan: ${todayBooking.booking.namaPemesan}",
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Jam: ${todayBooking.booking.jamMulai}-${todayBooking.booking.jamSelesai}",
                            fontSize = 14.sp
                        )
                        if (isOccupied && remainingText != null) {
                            Text(
                                text = remainingText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Daftar Booking",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
        }

        if (lapanganBookings.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.CalendarMonth,
                    title = "Belum ada jadwal",
                    subtitle = "Lapangan ${lapangan?.namaLapangan ?: ""} masih kosong"
                )
            }
        } else {
            items(lapanganBookings, key = { it.booking.id }) { item ->
                BookingListItem(
                    item = item,
                    onClick = { onBookingClick(item.booking.id) }
                )
            }
        }
    }
}
