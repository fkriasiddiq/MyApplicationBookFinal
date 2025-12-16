package com.example.myapplication.presentation.damagereport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.DamageReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DamageReportState(
    val reports: List<com.example.myapplication.data.model.DamageReport> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class DamageReportViewModel(
    private val repository: DamageReportRepository = DamageReportRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DamageReportState())
    val uiState: StateFlow<DamageReportState> = _uiState.asStateFlow()

    init {
        loadDamageReports()
    }

    fun loadDamageReports() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            repository.getAllDamageReports().fold(
                onSuccess = { reports ->
                    _uiState.value = _uiState.value.copy(
                        reports = reports,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal memuat laporan kerusakan"
                    )
                }
            )
        }
    }
}



