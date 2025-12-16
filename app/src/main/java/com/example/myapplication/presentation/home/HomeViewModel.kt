package com.example.myapplication.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.AnnouncementData
import com.example.myapplication.data.repository.AnnouncementRepository
import com.example.myapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeState(
    val announcements: List<AnnouncementData> = emptyList(),
    val username: String = "Admin E-Library",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel(
    private val announcementRepository: AnnouncementRepository = AnnouncementRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeState())
    val uiState: StateFlow<HomeState> = _uiState.asStateFlow()

    init {
        loadAnnouncements()
        loadUserProfile()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            val user = userRepository.getCurrentUser()
            _uiState.value = _uiState.value.copy(
                username = user?.username ?: "Admin E-Library"
            )
        }
    }

    fun loadAnnouncements() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            announcementRepository.getAllAnnouncements().fold(
                onSuccess = { announcements ->
                    _uiState.value = _uiState.value.copy(
                        announcements = announcements.take(2),
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
            )
        }
    }
}

