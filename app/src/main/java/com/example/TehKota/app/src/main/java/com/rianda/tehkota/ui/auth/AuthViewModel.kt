package com.rianda.tehkota.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rianda.tehkota.data.local.entity.UserEntity
import com.rianda.tehkota.data.repository.OrderFlowRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val user: UserEntity, val role: String) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(
    private val repository: OrderFlowRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _pinInput = MutableStateFlow("")
    val pinInput: StateFlow<String> = _pinInput.asStateFlow()

    init {
        // Ensure default users and menu seed data exist on startup
        viewModelScope.launch {
            repository.ensureSeedData()
        }
    }

    fun onPinChanged(newPin: String) {
        _pinInput.value = newPin
    }

    fun appendPinDigit(digit: String) {
        if (_pinInput.value.length < 6) {
            _pinInput.value += digit
        }
    }

    fun deleteLastPinDigit() {
        if (_pinInput.value.isNotEmpty()) {
            _pinInput.value = _pinInput.value.dropLast(1)
        }
    }

    fun clearPin() {
        _pinInput.value = ""
    }

    fun loginWithCurrentPin() {
        val pin = _pinInput.value.trim()
        if (pin.isEmpty()) {
            _uiState.value = AuthUiState.Error("Silakan masukkan PIN akses terlebih dahulu!")
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val user = repository.validatePin(pin)
            if (user != null) {
                // Role validasi ("Kasir" atau "Owner")
                _uiState.value = AuthUiState.Success(user = user, role = user.role)
            } else {
                _uiState.value = AuthUiState.Error("PIN tidak valid! Silakan periksa kembali.")
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
        _pinInput.value = ""
    }
}
