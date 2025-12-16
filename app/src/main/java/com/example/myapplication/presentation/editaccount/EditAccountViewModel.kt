package com.example.myapplication.presentation.editaccount

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EditAccountState(
    val email: String = "",
    val username: String = "",
    val adminId: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class EditAccountViewModel(
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditAccountState())
    val uiState: StateFlow<EditAccountState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            val user = userRepository.getCurrentUser()
            if (user != null) {
                _uiState.value = _uiState.value.copy(
                    email = user.email ?: "",
                    username = user.username ?: "",
                    adminId = user.adminId ?: ""
                )
            }
        }
    }

    fun updateUsername(username: String) {
        _uiState.value = _uiState.value.copy(
            username = username,
            errorMessage = null
        )
    }

    fun updateAdminId(adminId: String) {
        _uiState.value = _uiState.value.copy(
            adminId = adminId,
            errorMessage = null
        )
    }

    fun updateProfile(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            userRepository.updateUserProfile(
                adminId = _uiState.value.adminId.ifBlank { null },
                username = _uiState.value.username.ifBlank { null }
            ).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal mengupdate profil"
                    )
                }
            )
        }
    }
}





