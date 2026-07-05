package com.example.bookinglapanganfutsal.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookinglapanganfutsal.data.entity.Booking
import com.example.bookinglapanganfutsal.ui.util.DateTimeFormatter
import com.example.bookinglapanganfutsal.ui.viewmodel.BookingViewModel

@OptIn(ExperimentalMaterial3Api::class)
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
    var selectedLapanganId by remember { mutableIntStateOf(preselectedLapanganId) }
    var tanggal by remember { mutableStateOf(DateTimeFormatter.formatTodayForStorage()) }
    var jamMulai by remember { mutableStateOf("08:00") }
    var jamSelesai by remember { mutableStateOf("09:00") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var lapanganExpanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val isEdit = bookingId > 0

    LaunchedEffect(bookingId, preselectedLapanganId) {
        if (isEdit) {
            bookingViewModel.getBookingById(bookingId)?.let { booking ->
                namaPemesan = booking.namaPemesan
                selectedLapanganId = booking.lapanganId
                tanggal = booking.tanggal
                jamMulai = booking.jamMulai
                jamSelesai = booking.jamSelesai
            }
        } else if (preselectedLapanganId > 0) {
            selectedLapanganId = preselectedLapanganId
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

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateTimeFormatter.storageDateToMillis(tanggal)
                ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        tanggal = DateTimeFormatter.millisToStorageDate(millis)
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showStartTimePicker) {
        val (startHour, startMinute) = DateTimeFormatter.parseTime(jamMulai)
        val timePickerState = rememberTimePickerState(
            initialHour = startHour,
            initialMinute = startMinute,
            is24Hour = true
        )
        DatePickerDialog(
            onDismissRequest = { showStartTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    jamMulai = DateTimeFormatter.formatTime(timePickerState.hour, timePickerState.minute)
                    showStartTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showStartTimePicker = false }) { Text("Batal") }
            }
        ) {
            TimePicker(state = timePickerState)
        }
    }

    if (showEndTimePicker) {
        val (endHour, endMinute) = DateTimeFormatter.parseTime(jamSelesai)
        val timePickerState = rememberTimePickerState(
            initialHour = endHour,
            initialMinute = endMinute,
            is24Hour = true
        )
        DatePickerDialog(
            onDismissRequest = { showEndTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    jamSelesai = DateTimeFormatter.formatTime(timePickerState.hour, timePickerState.minute)
                    showEndTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showEndTimePicker = false }) { Text("Batal") }
            }
        ) {
            TimePicker(state = timePickerState)
        }
    }

    val selectedLapanganName = lapanganList.find { it.id == selectedLapanganId }?.namaLapangan
        ?: "Pilih Lapangan"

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

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedTextField(
                    value = selectedLapanganName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Lapangan") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            lapanganExpanded = true
                        },
                    shape = RoundedCornerShape(8.dp)
                )

                DropdownMenu(
                    expanded = lapanganExpanded,
                    onDismissRequest = {
                        lapanganExpanded = false
                    }
                ) {
                    lapanganList.forEach { lapangan ->
                        DropdownMenuItem(
                            text = {
                                Text(lapangan.namaLapangan)
                            },
                            onClick = {
                                selectedLapanganId = lapangan.id
                                lapanganExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = DateTimeFormatter.formatDisplayDate(tanggal),
                onValueChange = {},
                readOnly = true,
                label = { Text("Tanggal") },
                placeholder = { Text("dd/mm/yyyy") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true },
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = jamMulai,
                onValueChange = {},
                readOnly = true,
                label = { Text("Jam Mulai") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showStartTimePicker = true },
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = jamSelesai,
                onValueChange = {},
                readOnly = true,
                label = { Text("Jam Selesai") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showEndTimePicker = true },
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
                            bookingViewModel.saveBooking(
                                Booking(
                                    id = bookingId,
                                    namaPemesan = namaPemesan.trim(),
                                    lapanganId = selectedLapanganId,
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
                        bookingViewModel.saveBooking(
                            Booking(
                                id = 0,
                                namaPemesan = namaPemesan.trim(),
                                lapanganId = selectedLapanganId,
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
