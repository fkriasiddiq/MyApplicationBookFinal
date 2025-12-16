package com.example.myapplication.presentation.manageannouncement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.AnnouncementData
import com.example.myapplication.data.repository.AnnouncementRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ManageAnnouncementState(
    val announcements: List<AnnouncementData> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ManageAnnouncementViewModel(
    private val repository: AnnouncementRepository = AnnouncementRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageAnnouncementState())
    val uiState: StateFlow<ManageAnnouncementState> = _uiState.asStateFlow()

    init {
        loadAnnouncements()
    }

    fun loadAnnouncements() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            repository.getAllAnnouncements().fold(
                onSuccess = { announcements ->
                    _uiState.value = _uiState.value.copy(
                        announcements = announcements,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal memuat pengumuman"
                    )
                }
            )
        }
    }

    fun deleteAnnouncement(id: Int) {
        viewModelScope.launch {
            repository.deleteAnnouncement(id).fold(
                onSuccess = {
                    loadAnnouncements()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Gagal menghapus pengumuman"
                    )
                }
            )
        }
    }
}





