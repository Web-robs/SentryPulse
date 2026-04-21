package com.example.sentrypulse_front.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sentrypulse_front.SentryPulseApp
import com.example.sentrypulse_front.data.api.PackageInput
import com.example.sentrypulse_front.data.api.VulnerablePackage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DependenciesViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SentryPulseApp).repository

    private val _state = MutableStateFlow<UiState<List<VulnerablePackage>>>(UiState.Idle)
    val state: StateFlow<UiState<List<VulnerablePackage>>> = _state

    private val _packages = MutableStateFlow<List<PackageInput>>(emptyList())
    val packages: StateFlow<List<PackageInput>> = _packages

    fun addPackage(name: String, ecosystem: String, version: String) {
        _packages.value = _packages.value + PackageInput(name, ecosystem, version)
    }

    fun removePackage(index: Int) {
        _packages.value = _packages.value.toMutableList().also { it.removeAt(index) }
    }

    fun scan() {
        val pkgs = _packages.value
        if (pkgs.isEmpty()) return
        viewModelScope.launch {
            _state.value = UiState.Loading
            repo.scanDependencies(pkgs).fold(
                onSuccess = { _state.value = UiState.Success(it) },
                onFailure = { _state.value = UiState.Error(it.message ?: "Scan failed") }
            )
        }
    }

    fun reset() {
        _state.value = UiState.Idle
        _packages.value = emptyList()
    }
}
