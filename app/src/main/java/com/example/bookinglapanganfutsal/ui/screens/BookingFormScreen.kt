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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.bookinglapanganfutsal.data.entity.Booking
import com.example.bookinglapanganfutsal.ui.viewmodel.BookingViewModel
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@Composable
fun BookingFormScreen(
    bookingId: Int,
    preselectedLapanganId: Int,
    bookingViewModel: BookingViewModel,
    onSaved: () -> Unit,
    onCancel: () -> Unit = onSaved,
    modifier: Modifier = Modifier
) {
    val lapanganList by bookingViewModel.lapanganList.collectAsState()
    var namaPemesan by remember { mutableStateOf("") }
    var namaLapangan by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf("") }
    var jamMulai by remember { mutableStateOf("") }
    var jamSelesai by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isEdit = bookingId > 0

    LaunchedEffect(bookingId, lapanganList) {
        if (isEdit) {
            bookingViewModel.getBookingById(bookingId)?.let { booking ->
                namaPemesan = booking.namaPemesan
                namaLapangan =
                    lapanganList.find { it.id == booking.lapanganId }
                        ?.namaLapangan ?: ""
                tanggal = booking.tanggal
                jamMulai = booking.jamMulai
                jamSelesai = booking.jamSelesai
            }
        }
    }

    LaunchedEffect(bookingViewModel.uiMessage, bookingViewModel.uiError) {
        bookingViewModel.uiMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            bookingViewModel.clearMessages()
        }
        bookingViewModel.uiError?.let { error ->
            snackbarHostState.showSnackbar(error)
            bookingViewModel.clearMessages()
        }
    }


    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = if (isEdit) "Edit Booking" else "Booking Lapangan",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            OutlinedTextField(
                value = namaPemesan,
                onValueChange = { namaPemesan = it },
                label = { Text("Nama Pemesan") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = namaLapangan,
                onValueChange = { namaLapangan = it },
                label = { Text("Lapangan") },
                placeholder = { Text("Contoh: Lapangan A") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = tanggal,
                onValueChange = { tanggal = it },
                label = { Text("Tanggal") },
                placeholder = { Text("yyyy-MM-dd") },
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = jamMulai,
                onValueChange = { jamMulai = it },
                label = { Text("Jam Mulai") },
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = jamSelesai,
                onValueChange = { jamSelesai = it },
                label = { Text("Jam Selesai") },
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))

            if (isEdit) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Batal")
                    }
                    Button(
                        onClick = {
                            val lapanganId = lapanganList
                                .find {
                                    it.namaLapangan.equals(
                                        namaLapangan.trim(),
                                        ignoreCase = true
                                    )
                                }?.id

                            if (lapanganId == null) {

                                val daftarLapangan = lapanganList.joinToString(", ") { it.namaLapangan }

                                bookingViewModel.clearMessages()

                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Nama lapangan tidak ditemukan. Gunakan: $daftarLapangan"
                                    )
                                }

                                return@Button
                            }



                            bookingViewModel.saveBooking(
                                Booking(
                                    id = bookingId,
                                    namaPemesan = namaPemesan.trim(),
                                    lapanganId = lapanganId,
                                    tanggal = tanggal,
                                    jamMulai = jamMulai,
                                    jamSelesai = jamSelesai,
                                    status = Booking.STATUS_AKTIF
                                ),
                                onSaved
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        enabled = lapanganList.isNotEmpty()
                    ) {
                        Text("Simpan")
                    }
                }
            } else {
                Button(
                    onClick = {
                        val lapanganId = lapanganList
                            .find {
                                it.namaLapangan.equals(
                                    namaLapangan.trim(),
                                    ignoreCase = true
                                )
                            }?.id

                        if (lapanganId == null) {
                            val daftarLapangan = lapanganList.joinToString(", ") { it.namaLapangan }

                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Nama lapangan tidak ditemukan. Gunakan: $daftarLapangan"
                                )
                            }

                            return@Button
                        }

                        bookingViewModel.saveBooking(
                            Booking(
                                id = 0,
                                namaPemesan = namaPemesan.trim(),
                                lapanganId = lapanganId,
                                tanggal = tanggal,
                                jamMulai = jamMulai,
                                jamSelesai = jamSelesai,
                                status = Booking.STATUS_AKTIF
                            ),
                            onSaved
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    enabled = lapanganList.isNotEmpty()
                ) {
                    Text("Simpan")
                }
            }
        }
    }
}
