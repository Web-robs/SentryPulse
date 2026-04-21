package com.example.sentrypulse_front.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sentrypulse_front.SentryPulseApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RemediateViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SentryPulseApp).repository

    private val _state = MutableStateFlow<UiState<String>>(UiState.Idle)
    val state: StateFlow<UiState<String>> = _state

    fun remediate(source: String, severity: String, title: String, description: String) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            repo.remediate(source, severity, title, description).fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = { _state.value = UiState.Error(it.message ?: "Remediation failed") }
            )
        }
    }

    fun reset() { _state.value = UiState.Idle }
}
