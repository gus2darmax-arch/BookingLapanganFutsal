package com.example.bookinglapanganfutsal.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookinglapanganfutsal.ui.components.BookingListItem
import com.example.bookinglapanganfutsal.ui.components.CourtStatusCard
import com.example.bookinglapanganfutsal.ui.components.EmptyState
import com.example.bookinglapanganfutsal.ui.viewmodel.BookingViewModel

@Composable
fun HomeScreen(
    bookingViewModel: BookingViewModel,
    onCourtClick: (Int) -> Unit,
    onBookingClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val courtStatuses by bookingViewModel.courtStatuses.collectAsState()
    val activeBookings by bookingViewModel.activeBookings.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredBookings = if (searchQuery.isBlank()) {
        activeBookings
    } else {
        activeBookings.filter {
            it.booking.namaPemesan.contains(searchQuery, ignoreCase = true) ||
                (it.lapangan?.namaLapangan?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Lapangan",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                courtStatuses.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { status ->
                            CourtStatusCard(
                                status = status,
                                onClick = { onCourtClick(status.lapanganId) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (row.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar Booking",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                IconButton(onClick = { /* search via query toggle */ }) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (filteredBookings.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.Search,
                    title = "Belum ada booking aktif",
                    subtitle = "Buat booking baru melalui menu tambah"
                )
            }
        } else {
            items(filteredBookings, key = { it.booking.id }) { item ->
                BookingListItem(
                    item = item,
                    onClick = { onBookingClick(item.booking.id) }
                )
            }
        }
    }
}
