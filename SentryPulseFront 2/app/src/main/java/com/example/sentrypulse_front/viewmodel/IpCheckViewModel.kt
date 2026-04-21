package com.example.sentrypulse_front.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sentrypulse_front.SentryPulseApp
import com.example.sentrypulse_front.data.api.IpCheckResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class IpCheckViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SentryPulseApp).repository

    private val _state = MutableStateFlow<UiState<IpCheckResponse>>(UiState.Idle)
    val state: StateFlow<UiState<IpCheckResponse>> = _state

    fun check(ip: String) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            repo.checkIp(ip).fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = { _state.value = UiState.Error(it.message ?: "IP check failed") }
            )
        }
    }

    fun reset() { _state.value = UiState.Idle }
}
