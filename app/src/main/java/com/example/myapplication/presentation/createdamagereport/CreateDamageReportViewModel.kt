package com.example.myapplication.presentation.createdamagereport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.DamageReportRepository
import com.example.myapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

data class CreateDamageReportState(
    val bookTitle: String = "",
    val bookAuthor: String = "",
    val bookCategory: String = "",
    val bookCode: String = "",
    val damageCategory: String = "",
    val damageDetails: String = "",
    val proofImageFile: File? = null,
    val isLoading: Boolean = false,
    val isUploading: Boolean = false,
    val errorMessage: String? = null
)

class CreateDamageReportViewModel(
    private val repository: DamageReportRepository = DamageReportRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateDamageReportState())
    val uiState: StateFlow<CreateDamageReportState> = _uiState.asStateFlow()

    fun updateBookTitle(title: String) {
        _uiState.value = _uiState.value.copy(bookTitle = title)
    }

    fun updateBookAuthor(author: String) {
        _uiState.value = _uiState.value.copy(bookAuthor = author)
    }

    fun updateBookCategory(category: String) {
        _uiState.value = _uiState.value.copy(bookCategory = category)
    }

    fun updateBookCode(code: String) {
        _uiState.value = _uiState.value.copy(bookCode = code)
    }

    fun updateDamageCategory(category: String) {
        _uiState.value = _uiState.value.copy(damageCategory = category)
    }

    fun updateDamageDetails(details: String) {
        _uiState.value = _uiState.value.copy(damageDetails = details)
    }

    fun setProofImage(file: File) {
        _uiState.value = _uiState.value.copy(proofImageFile = file)
    }

    fun submitReport(onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (_uiState.value.bookTitle.isBlank() || 
                _uiState.value.bookAuthor.isBlank() ||
                _uiState.value.bookCategory.isBlank() ||
                _uiState.value.bookCode.isBlank() ||
                _uiState.value.damageCategory.isBlank() ||
                _uiState.value.damageDetails.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Semua field harus diisi"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                isUploading = _uiState.value.proofImageFile != null,
                errorMessage = null
            )

            var proofImageUrl: String? = null

            _uiState.value.proofImageFile?.let { file ->
                repository.uploadProofImage(file).fold(
                    onSuccess = { url ->
                        proofImageUrl = url
                        _uiState.value = _uiState.value.copy(isUploading = false)
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isUploading = false,
                            errorMessage = error.message ?: "Gagal mengupload bukti"
                        )
                        return@launch
                    }
                )
            }

            val user = userRepository.getCurrentUser()
            val adminName = user?.username ?: "Admin"

            repository.addDamageReport(
                bookTitle = _uiState.value.bookTitle,
                bookAuthor = _uiState.value.bookAuthor,
                bookCategory = _uiState.value.bookCategory,
                bookCode = _uiState.value.bookCode,
                damageCategory = _uiState.value.damageCategory,
                damageDetails = _uiState.value.damageDetails,
                proofImageUrl = proofImageUrl,
                adminName = adminName
            ).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        bookTitle = "",
                        bookAuthor = "",
                        bookCategory = "",
                        bookCode = "",
                        damageCategory = "",
                        damageDetails = "",
                        proofImageFile = null
                    )
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal menambahkan laporan"
                    )
                }
            )
        }
    }
}



