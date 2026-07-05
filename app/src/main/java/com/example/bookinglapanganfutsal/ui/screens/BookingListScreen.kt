package com.example.bookinglapanganfutsal.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bookinglapanganfutsal.data.entity.Booking
import com.example.bookinglapanganfutsal.data.repository.BookingWithLapangan
import com.example.bookinglapanganfutsal.ui.components.BookingCard
import com.example.bookinglapanganfutsal.ui.components.ConfirmDialog
import com.example.bookinglapanganfutsal.ui.components.EmptyState
import com.example.bookinglapanganfutsal.ui.viewmodel.BookingViewModel

private enum class BookingFilter { ALL, AKTIF, BATAL }

@Composable
fun BookingListScreen(
    bookingViewModel: BookingViewModel,
    onAddBooking: () -> Unit,
    onEditBooking: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookingList by bookingViewModel.bookingList.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var filter by remember { mutableStateOf(BookingFilter.ALL) }
    var bookingToCancel by remember { mutableStateOf<BookingWithLapangan?>(null) }
    var bookingToDelete by remember { mutableStateOf<BookingWithLapangan?>(null) }

    val filteredList = when (filter) {
        BookingFilter.ALL -> bookingList
        BookingFilter.AKTIF -> bookingList.filter { it.booking.status == Booking.STATUS_AKTIF }
        BookingFilter.BATAL -> bookingList.filter { it.booking.status == Booking.STATUS_BATAL }
    }

    LaunchedEffect(bookingViewModel.uiMessage) {
        bookingViewModel.uiMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            bookingViewModel.clearMessages()
        }
    }

    bookingToCancel?.let { item ->
        ConfirmDialog(
            title = "Batalkan Booking",
            message = "Yakin ingin membatalkan booking ${item.booking.namaPemesan}?",
            confirmText = "Batalkan",
            onConfirm = {
                bookingViewModel.cancelBooking(item.booking) {
                    bookingToCancel = null
                }
            },
            onDismiss = { bookingToCancel = null }
        )
    }

    bookingToDelete?.let { item ->
        ConfirmDialog(
            title = "Hapus Booking",
            message = "Yakin ingin menghapus booking ${item.booking.namaPemesan}?",
            onConfirm = {
                bookingViewModel.deleteBooking(item.booking) {
                    bookingToDelete = null
                }
            },
            onDismiss = { bookingToDelete = null }
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddBooking) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Booking")
            }
        }
    ) { innerPadding ->
        if (bookingList.isEmpty()) {
            EmptyState(
                icon = Icons.Default.CalendarMonth,
                title = "Belum ada booking",
                subtitle = "Tap tombol + untuk membuat booking baru",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = filter == BookingFilter.ALL,
                            onClick = { filter = BookingFilter.ALL },
                            label = { Text("Semua") }
                        )
                        FilterChip(
                            selected = filter == BookingFilter.AKTIF,
                            onClick = { filter = BookingFilter.AKTIF },
                            label = { Text("Aktif") }
                        )
                        FilterChip(
                            selected = filter == BookingFilter.BATAL,
                            onClick = { filter = BookingFilter.BATAL },
                            label = { Text("Batal") }
                        )
                    }
                }
                items(filteredList, key = { it.booking.id }) { item ->
                    BookingCard(
                        item = item,
                        onEdit = { onEditBooking(item.booking.id) },
                        onCancel = { bookingToCancel = item },
                        onDelete = { bookingToDelete = item }
                    )
                }
            }
        }
    }
}
