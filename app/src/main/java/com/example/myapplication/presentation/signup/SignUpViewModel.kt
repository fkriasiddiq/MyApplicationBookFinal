package com.example.myapplication.presentation.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.SignUpState
import com.example.myapplication.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SignUpViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpState())
    val uiState: StateFlow<SignUpState> = _uiState.asStateFlow()

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(
            name = name,
            errorMessage = null
        )
    }

    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(
            password = password,
            errorMessage = null
        )
    }

    fun togglePasswordVisibility() {
        _uiState.value = _uiState.value.copy(
            isPasswordVisible = !_uiState.value.isPasswordVisible
        )
    }

    fun toggleTermsAccepted() {
        _uiState.value = _uiState.value.copy(
            isTermsAccepted = !_uiState.value.isTermsAccepted
        )
    }

    fun signUp(onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            try {
                if (!_uiState.value.isTermsAccepted) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Anda harus menyetujui Terms of Service"
                    )
                    return@launch
                }

                if (_uiState.value.password.length < 8) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Password minimal 8 karakter"
                    )
                    return@launch
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = true,
                    errorMessage = null
                )

                val email = _uiState.value.name
                repository.signUp(
                    email = email,
                    password = _uiState.value.password
                ).fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        onSuccess(email)
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal melakukan sign up"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Terjadi kesalahan: ${e.message}"
                )
            }
        }
    }
}

