package com.example.myapplication.presentation.createannouncement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.AnnouncementData
import com.example.myapplication.data.model.AnnouncementState
import com.example.myapplication.data.repository.AnnouncementRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CreateAnnouncementViewModel(
    private val repository: AnnouncementRepository = AnnouncementRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnnouncementState())
    val uiState: StateFlow<AnnouncementState> = _uiState.asStateFlow()

    fun loadAnnouncement(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            repository.getAllAnnouncements().fold(
                onSuccess = { announcements ->
                    val announcement = announcements.find { it.id == id }
                    if (announcement != null) {
                        _uiState.value = _uiState.value.copy(
                            title = announcement.title,
                            description = announcement.description,
                            publicationDate = announcement.publicationDate,
                            attachmentUrl = announcement.attachmentUrl,
                            sendNotification = announcement.sendNotification,
                            isScheduled = announcement.isScheduled,
                            isLoading = false
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Pengumuman tidak ditemukan"
                        )
                    }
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

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(
            title = title,
            errorMessage = null
        )
    }

    fun updateDescription(description: String) {
        val limitedDescription = if (description.length > 500) {
            description.take(500)
        } else {
            description
        }
        _uiState.value = _uiState.value.copy(
            description = limitedDescription,
            errorMessage = null
        )
    }

    fun setAttachmentFile(file: File) {
        _uiState.value = _uiState.value.copy(
            attachmentFile = file,
            errorMessage = null
        )
    }

    fun removeAttachment() {
        _uiState.value = _uiState.value.copy(
            attachmentFile = null,
            attachmentUrl = null,
            errorMessage = null
        )
    }

    fun updateSendNotification(send: Boolean) {
        _uiState.value = _uiState.value.copy(
            sendNotification = send,
            errorMessage = null
        )
    }

    fun updateIsScheduled(scheduled: Boolean) {
        _uiState.value = _uiState.value.copy(
            isScheduled = scheduled,
            errorMessage = null
        )
        if (!scheduled) {
            val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(Calendar.getInstance().time)
            _uiState.value = _uiState.value.copy(publicationDate = currentDate)
        }
    }

    fun updatePublicationDate(date: String) {
        _uiState.value = _uiState.value.copy(
            publicationDate = date,
            errorMessage = null
        )
    }

    fun saveDraft(onSuccess: () -> Unit) {
        postAnnouncement(null, onSuccess)
    }

    fun postAnnouncement(announcementId: Int?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (_uiState.value.title.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Judul pengumuman tidak boleh kosong"
                )
                return@launch
            }

            if (_uiState.value.description.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Deskripsi pengumuman tidak boleh kosong"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                isUploading = _uiState.value.attachmentFile != null,
                errorMessage = null
            )

            var attachmentUrl: String? = _uiState.value.attachmentUrl

            _uiState.value.attachmentFile?.let { file ->
                repository.uploadAttachment(file).fold(
                    onSuccess = { url ->
                        attachmentUrl = url
                        _uiState.value = _uiState.value.copy(isUploading = false)
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isUploading = false,
                            errorMessage = error.message ?: "Gagal mengupload file"
                        )
                        return@launch
                    }
                )
            }

            val publicationDate = if (_uiState.value.isScheduled && _uiState.value.publicationDate.isNotBlank()) {
                _uiState.value.publicationDate
            } else {
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(Calendar.getInstance().time)
            }

            if (announcementId != null) {
                repository.updateAnnouncement(
                    id = announcementId,
                    title = _uiState.value.title,
                    description = _uiState.value.description,
                    publicationDate = publicationDate,
                    attachmentUrl = attachmentUrl,
                    sendNotification = _uiState.value.sendNotification,
                    isScheduled = _uiState.value.isScheduled
                ).fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        onSuccess()
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal mengupdate pengumuman"
                        )
                    }
                )
            } else {
                repository.addAnnouncement(
                    title = _uiState.value.title,
                    description = _uiState.value.description,
                    publicationDate = publicationDate,
                    attachmentUrl = attachmentUrl,
                    sendNotification = _uiState.value.sendNotification,
                    isScheduled = _uiState.value.isScheduled
                ).fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        onSuccess()
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal menambahkan pengumuman"
                        )
                    }
                )
            }
        }
    }
}





