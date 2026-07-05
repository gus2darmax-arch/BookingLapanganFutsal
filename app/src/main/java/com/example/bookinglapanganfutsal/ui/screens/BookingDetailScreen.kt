package com.example.bookinglapanganfutsal.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookinglapanganfutsal.data.repository.BookingWithLapangan
import com.example.bookinglapanganfutsal.ui.components.ConfirmDialog
import com.example.bookinglapanganfutsal.ui.util.DateTimeFormatter
import com.example.bookinglapanganfutsal.ui.viewmodel.BookingViewModel

@Composable
fun BookingDetailScreen(
    bookingId: Int,
    bookingViewModel: BookingViewModel,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bookingList by bookingViewModel.bookingList.collectAsState()
    val item = bookingList.find { it.booking.id == bookingId }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bookingViewModel.uiMessage) {
        bookingViewModel.uiMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            bookingViewModel.clearMessages()
        }
    }

    if (showDeleteDialog && item != null) {
        ConfirmDialog(
            title = "Hapus Booking",
            message = "Yakin ingin menghapus booking ${item.booking.namaPemesan}?",
            confirmText = "Ya",
            dismissText = "Tidak",
            onConfirm = {
                bookingViewModel.deleteBooking(item.booking) {
                    showDeleteDialog = false
                    onDeleted()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (item == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Text(text = "Booking tidak ditemukan")
            }
        } else {
            BookingDetailContent(
                item = item,
                onDelete = { showDeleteDialog = true },
                onEdit = { onEdit(bookingId) },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun BookingDetailContent(
    item: BookingWithLapangan,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Detail Booking",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier.padding(bottom = 20.dp)
        )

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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DetailRow(label = "Nama Pemesan", value = item.booking.namaPemesan)
                DetailRow(label = "Lapangan", value = item.lapangan?.namaLapangan ?: "-")
                DetailRow(label = "Tanggal", value = DateTimeFormatter.formatDisplayDate(item.booking.tanggal))
                DetailRow(label = "Jam Mulai", value = item.booking.jamMulai)
                DetailRow(label = "Jam Selesai", value = item.booking.jamSelesai)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Hapus")
            }
            Button(
                onClick = onEdit,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Edit")
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
