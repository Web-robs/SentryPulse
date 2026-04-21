package com.example.sentrypulse_front.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sentrypulse_front.SentryPulseApp
import com.example.sentrypulse_front.data.api.SecretAlert
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SecretsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SentryPulseApp).repository

    private val _state = MutableStateFlow<UiState<List<SecretAlert>>>(UiState.Idle)
    val state: StateFlow<UiState<List<SecretAlert>>> = _state

    fun scan(repo: String) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            this@SecretsViewModel.repo.fetchSecrets(repo).fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = { _state.value = UiState.Error(it.message ?: "Failed to scan secrets") }
            )
        }
    }
}
