package com.example.myapplication.presentation.managecategory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ManageCategoryState(
    val categories: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ManageCategoryViewModel(
    private val repository: CategoryRepository = CategoryRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageCategoryState())
    val uiState: StateFlow<ManageCategoryState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            repository.getAllCategories().fold(
                onSuccess = { categories ->
                    _uiState.value = _uiState.value.copy(
                        categories = categories,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal memuat kategori"
                    )
                }
            )
        }
    }

    fun addCategory(category: String) {
        viewModelScope.launch {
            repository.addCategory(category).fold(
                onSuccess = {
                    loadCategories()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Gagal menambahkan kategori"
                    )
                }
            )
        }
    }

    fun updateCategory(oldCategory: String, newCategory: String) {
        viewModelScope.launch {
            repository.updateCategory(oldCategory, newCategory).fold(
                onSuccess = {
                    loadCategories()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Gagal mengupdate kategori"
                    )
                }
            )
        }
    }

    fun deleteCategory(category: String) {
        viewModelScope.launch {
            repository.deleteCategory(category).fold(
                onSuccess = {
                    loadCategories()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Gagal menghapus kategori"
                    )
                }
            )
        }
    }
}





