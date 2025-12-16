package com.example.myapplication.presentation.emailverification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.EmailVerificationState
import com.example.myapplication.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EmailVerificationViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmailVerificationState())
    val uiState: StateFlow<EmailVerificationState> = _uiState.asStateFlow()

    fun setEmail(email: String) {
        _uiState.value = _uiState.value.copy(email = email)
    }

    fun resendVerificationEmail() {
        viewModelScope.launch {
            val email = _uiState.value.email
            if (email.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Email tidak ditemukan"
                )
                return@launch
            }
            
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                canResend = false,
                errorMessage = null,
                isResendSuccess = false
            )
            
            repository.resendVerificationEmail(email).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        canResend = true,
                        isResendSuccess = true
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        canResend = true,
                        errorMessage = error.message ?: "Gagal mengirim ulang email"
                    )
                }
            )
        }
    }

    fun checkEmailVerified(onVerified: () -> Unit, onNotVerified: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            val verified = repository.isEmailVerified()
            if (verified) {
                _uiState.value = _uiState.value.copy(isLoading = false)
                onVerified()
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Email belum terkonfirmasi. Cek inbox atau kirim ulang email."
                )
                onNotVerified()
            }
        }
    }
}

