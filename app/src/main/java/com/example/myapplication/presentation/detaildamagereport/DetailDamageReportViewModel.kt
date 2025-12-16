package com.example.myapplication.presentation.detaildamagereport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.DamageReport
import com.example.myapplication.data.repository.DamageReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailDamageReportState(
    val report: DamageReport? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class DetailDamageReportViewModel(
    private val repository: DamageReportRepository = DamageReportRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailDamageReportState())
    val uiState: StateFlow<DetailDamageReportState> = _uiState.asStateFlow()

    fun loadDamageReport(reportId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            repository.getDamageReportById(reportId).fold(
                onSuccess = { report ->
                    _uiState.value = _uiState.value.copy(
                        report = report,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal memuat detail laporan"
                    )
                }
            )
        }
    }
}



