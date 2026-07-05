package com.example.bookinglapanganfutsal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookinglapanganfutsal.data.entity.Lapangan
import com.example.bookinglapanganfutsal.data.repository.LapanganRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LapanganViewModel(
    private val repository: LapanganRepository
) : ViewModel() {

    val lapanganList: StateFlow<List<Lapangan>> = repository.allLapangan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var uiMessage: String? = null
        private set

    fun saveLapangan(lapangan: Lapangan, onSuccess: () -> Unit) {
        if (lapangan.namaLapangan.isBlank()) {
            uiMessage = "Nama lapangan wajib diisi"
            return
        }
        viewModelScope.launch {
            if (lapangan.id == 0) {
                repository.insertLapangan(lapangan)
                uiMessage = "Lapangan berhasil ditambahkan"
            } else {
                repository.updateLapangan(lapangan)
                uiMessage = "Lapangan berhasil diperbarui"
            }
            onSuccess()
        }
    }

    fun deleteLapangan(lapangan: Lapangan, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.deleteLapangan(lapangan)
            uiMessage = "Lapangan berhasil dihapus"
            onSuccess()
        }
    }

    suspend fun getLapanganById(id: Int): Lapangan? = repository.getLapanganById(id)

    fun clearMessage() {
        uiMessage = null
    }
}

class LapanganViewModelFactory(
    private val repository: LapanganRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LapanganViewModel::class.java)) {
            return LapanganViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
