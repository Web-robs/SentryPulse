package com.example.sentrypulse_front.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sentrypulse_front.SentryPulseApp
import com.example.sentrypulse_front.data.preferences.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = (app as SentryPulseApp).preferences

    val baseUrl: StateFlow<String> = prefs.baseUrl
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences.DEFAULT_BASE_URL)
    val username: StateFlow<String> = prefs.username
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    fun save(baseUrl: String, username: String, password: String) {
        viewModelScope.launch {
            prefs.saveCredentials(baseUrl, username, password)
        }
    }
}
