package com.example.sentrypulse_front.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sentrypulse_front.SentryPulseApp
import com.example.sentrypulse_front.data.local.AlertEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AlertsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SentryPulseApp).repository

    private val _state = MutableStateFlow<UiState<List<AlertEntity>>>(UiState.Idle)
    val state: StateFlow<UiState<List<AlertEntity>>> = _state

    init {
        loadCached()
    }

    private fun loadCached() {
        viewModelScope.launch {
            repo.getCachedAlerts().collect { cached ->
                if (cached.isNotEmpty()) _state.value = UiState.Success(cached)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            repo.fetchAlerts().fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = { _state.value = UiState.Error(it.message ?: "Failed to load alerts") }
            )
        }
    }
}
