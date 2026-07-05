package com.example.bookinglapanganfutsal.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_profile")

data class UserProfile(
    val username: String = "admin",
    val email: String = "admin@tanjungsari.com",
    val password: String = "123456"
)

class ProfileRepository(private val context: Context) {

    private object Keys {
        val USERNAME = stringPreferencesKey("username")
        val EMAIL = stringPreferencesKey("email")
        val PASSWORD = stringPreferencesKey("password")
    }

    val profile: Flow<UserProfile> = context.profileDataStore.data.map { prefs ->
        UserProfile(
            username = prefs[Keys.USERNAME] ?: "admin",
            email = prefs[Keys.EMAIL] ?: "admin@tanjungsari.com",
            password = prefs[Keys.PASSWORD] ?: "123456"
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.profileDataStore.edit { prefs ->
            prefs[Keys.USERNAME] = profile.username
            prefs[Keys.EMAIL] = profile.email
            prefs[Keys.PASSWORD] = profile.password
        }
    }
}
