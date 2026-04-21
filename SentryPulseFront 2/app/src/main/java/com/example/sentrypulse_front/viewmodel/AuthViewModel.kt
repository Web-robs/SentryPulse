package com.example.sentrypulse_front.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sentrypulse_front.SentryPulseApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SentryPulseApp).repository
    private val prefs = (app as SentryPulseApp).preferences

    private val _loginState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val loginState: StateFlow<UiState<Unit>> = _loginState

    val savedToken = prefs.token.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun login(baseUrl: String, username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            repo.login(baseUrl, username, password).fold(
                onSuccess = { _loginState.value = UiState.Success(Unit) },
                onFailure = { _loginState.value = UiState.Error(it.message ?: "Login failed") }
            )
        }
    }

    fun logout() {
        viewModelScope.launch { repo.logout() }
        _loginState.value = UiState.Idle
    }

    fun resetState() {
        _loginState.value = UiState.Idle
    }
}
