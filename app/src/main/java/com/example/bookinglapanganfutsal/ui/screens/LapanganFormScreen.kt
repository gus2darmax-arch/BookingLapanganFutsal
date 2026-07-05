package com.example.bookinglapanganfutsal.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bookinglapanganfutsal.data.entity.Lapangan
import com.example.bookinglapanganfutsal.ui.viewmodel.LapanganViewModel

@Composable
fun LapanganFormScreen(
    lapanganId: Int,
    lapanganViewModel: LapanganViewModel,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    var namaLapangan by remember { mutableStateOf("") }
    var hargaPerJam by remember { mutableStateOf("") }
    var keterangan by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val isEdit = lapanganId > 0

    LaunchedEffect(lapanganId) {
        if (isEdit) {
            lapanganViewModel.getLapanganById(lapanganId)?.let { lapangan ->
                namaLapangan = lapangan.namaLapangan
                hargaPerJam = lapangan.hargaPerJam.toString()
                keterangan = lapangan.keterangan
            }
        }
    }

    LaunchedEffect(lapanganViewModel.uiMessage) {
        lapanganViewModel.uiMessage?.let { message ->
            if (message.contains("wajib")) {
                snackbarHostState.showSnackbar(message)
                lapanganViewModel.clearMessage()
            }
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
            Text(text = if (isEdit) "Edit Lapangan" else "Tambah Lapangan")
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = namaLapangan,
                onValueChange = { namaLapangan = it },
                label = { Text("Nama Lapangan") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = hargaPerJam,
                onValueChange = { hargaPerJam = it.filter { c -> c.isDigit() } },
                label = { Text("Harga per Jam (Rp)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = keterangan,
                onValueChange = { keterangan = it },
                label = { Text("Keterangan") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    lapanganViewModel.saveLapangan(
                        Lapangan(
                            id = if (isEdit) lapanganId else 0,
                            namaLapangan = namaLapangan.trim(),
                            hargaPerJam = hargaPerJam.toIntOrNull() ?: 0,
                            keterangan = keterangan.trim()
                        ),
                        onSaved
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Tambah Lapangan")
            }
        }
    }
}
