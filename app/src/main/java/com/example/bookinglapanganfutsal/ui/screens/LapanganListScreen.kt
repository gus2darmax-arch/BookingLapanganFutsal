package com.example.bookinglapanganfutsal.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bookinglapanganfutsal.data.entity.Lapangan
import com.example.bookinglapanganfutsal.ui.components.ConfirmDialog
import com.example.bookinglapanganfutsal.ui.components.EmptyState
import com.example.bookinglapanganfutsal.ui.components.LapanganCard
import com.example.bookinglapanganfutsal.ui.viewmodel.LapanganViewModel

@Composable
fun LapanganListScreen(
    lapanganViewModel: LapanganViewModel,
    onAddLapangan: () -> Unit,
    onEditLapangan: (Int) -> Unit,
    onBookLapangan: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lapanganList by lapanganViewModel.lapanganList.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var lapanganToDelete by remember { mutableStateOf<Lapangan?>(null) }

    LaunchedEffect(lapanganViewModel.uiMessage) {
        lapanganViewModel.uiMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            lapanganViewModel.clearMessage()
        }
    }

    lapanganToDelete?.let { lapangan ->
        ConfirmDialog(
            title = "Hapus Lapangan",
            message = "Yakin ingin menghapus ${lapangan.namaLapangan}? Booking terkait juga akan terhapus.",
            onConfirm = {
                lapanganViewModel.deleteLapangan(lapangan) {
                    lapanganToDelete = null
                }
            },
            onDismiss = { lapanganToDelete = null }
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddLapangan) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Lapangan")
            }
        }
    ) { innerPadding ->
        if (lapanganList.isEmpty()) {
            EmptyState(
                icon = Icons.Default.SportsSoccer,
                title = "Belum ada lapangan",
                subtitle = "Tap tombol + untuk menambahkan lapangan futsal",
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
                items(lapanganList, key = { it.id }) { lapangan ->
                    LapanganCard(
                        lapangan = lapangan,
                        onEdit = { onEditLapangan(lapangan.id) },
                        onDelete = { lapanganToDelete = lapangan },
                        onBook = { onBookLapangan(lapangan.id) }
                    )
                }
            }
        }
    }
}
