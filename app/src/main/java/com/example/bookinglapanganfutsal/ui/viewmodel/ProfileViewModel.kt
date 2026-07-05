package com.example.bookinglapanganfutsal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookinglapanganfutsal.data.repository.ProfileRepository
import com.example.bookinglapanganfutsal.data.repository.UserProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: ProfileRepository
) : ViewModel() {

    val profile: StateFlow<UserProfile> = repository.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserProfile())

    var uiMessage: String? = null
        private set

    var uiError: String? = null
        private set

    fun saveProfile(username: String, email: String, password: String, onSuccess: () -> Unit) {
        if (username.isBlank()) {
            uiError = "Username wajib diisi"
            return
        }
        if (email.isBlank()) {
            uiError = "Email wajib diisi"
            return
        }
        if (password.isBlank()) {
            uiError = "Password wajib diisi"
            return
        }

        viewModelScope.launch {
            repository.saveProfile(UserProfile(username.trim(), email.trim(), password))
            uiMessage = "Profil berhasil diperbarui"
            uiError = null
            onSuccess()
        }
    }

    fun clearMessages() {
        uiMessage = null
        uiError = null
    }
}

class ProfileViewModelFactory(
    private val repository: ProfileRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
