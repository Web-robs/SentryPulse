package com.example.sentrypulse_front.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sentrypulse_front.SentryPulseApp
import com.example.sentrypulse_front.data.api.DockerScanResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DockerViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SentryPulseApp).repository

    private val _state = MutableStateFlow<UiState<DockerScanResponse>>(UiState.Idle)
    val state: StateFlow<UiState<DockerScanResponse>> = _state

    fun scan(image: String) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            repo.scanDocker(image).fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = { _state.value = UiState.Error(it.message ?: "Docker scan failed") }
            )
        }
    }

    fun reset() { _state.value = UiState.Idle }
}
