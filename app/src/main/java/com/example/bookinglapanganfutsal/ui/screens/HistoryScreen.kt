package com.example.bookinglapanganfutsal.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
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
import com.example.bookinglapanganfutsal.ui.components.EmptyState
import com.example.bookinglapanganfutsal.ui.viewmodel.BookingViewModel
import androidx.compose.foundation.layout.Row

@Composable
fun HistoryScreen(
    bookingViewModel: BookingViewModel,
    onBookingClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val historyBookings by bookingViewModel.historyBookings.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = if (searchQuery.isBlank()) {
        historyBookings
    } else {
        historyBookings.filter {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat Booking",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                IconButton(onClick = { /* filter */ }) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (filteredList.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.History,
                    title = "Belum ada riwayat",
                    subtitle = "Booking yang sudah selesai akan muncul di sini"
                )
            }
        } else {
            items(filteredList, key = { it.booking.id }) { item ->
                BookingListItem(
                    item = item,
                    onClick = { onBookingClick(item.booking.id) }
                )
            }
        }
    }
}
