package com.example.myapplication.presentation.editbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.AddBookState
import com.example.myapplication.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class EditBookViewModel(
    private val repository: BookRepository = BookRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddBookState())
    val uiState: StateFlow<AddBookState> = _uiState.asStateFlow()

    fun loadBook(bookId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            repository.getBookById(bookId).fold(
                onSuccess = { book ->
                    _uiState.value = _uiState.value.copy(
                        title = book.title,
                        author = book.author,
                        category = book.category,
                        bookCode = book.bookCode,
                        series = book.series,
                        language = book.language,
                        publisher = book.publisher,
                        cityOfPublication = book.cityOfPublication,
                        yearOfPublication = book.yearOfPublication,
                        entryDate = book.entryDate,
                        description = book.description,
                        coverImageUri = book.coverUrl,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal memuat buku"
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

    fun updateAuthor(author: String) {
        _uiState.value = _uiState.value.copy(
            author = author,
            errorMessage = null
        )
    }

    fun updateCategory(category: String) {
        _uiState.value = _uiState.value.copy(
            category = category,
            errorMessage = null
        )
    }

    fun updateBookCode(bookCode: String) {
        _uiState.value = _uiState.value.copy(
            bookCode = bookCode,
            errorMessage = null
        )
    }

    fun updateSeries(series: String) {
        _uiState.value = _uiState.value.copy(
            series = series,
            errorMessage = null
        )
    }

    fun updateLanguage(language: String) {
        _uiState.value = _uiState.value.copy(
            language = language,
            errorMessage = null
        )
    }

    fun updatePublisher(publisher: String) {
        _uiState.value = _uiState.value.copy(
            publisher = publisher,
            errorMessage = null
        )
    }

    fun updateCityOfPublication(city: String) {
        _uiState.value = _uiState.value.copy(
            cityOfPublication = city,
            errorMessage = null
        )
    }

    fun updateYearOfPublication(year: String) {
        _uiState.value = _uiState.value.copy(
            yearOfPublication = year,
            errorMessage = null
        )
    }

    fun updateEntryDate(date: String) {
        _uiState.value = _uiState.value.copy(
            entryDate = date,
            errorMessage = null
        )
    }

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(
            description = description,
            errorMessage = null
        )
    }

    fun setCoverImage(file: File) {
        _uiState.value = _uiState.value.copy(
            coverImageFile = file,
            errorMessage = null
        )
    }

    fun updateBook(bookId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (_uiState.value.title.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Judul buku tidak boleh kosong"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                isUploading = _uiState.value.coverImageFile != null,
                errorMessage = null
            )

            var coverUrl: String? = _uiState.value.coverImageUri

            _uiState.value.coverImageFile?.let { file ->
                repository.uploadCoverImage(file).fold(
                    onSuccess = { url ->
                        coverUrl = url
                        _uiState.value = _uiState.value.copy(isUploading = false)
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isUploading = false,
                            errorMessage = error.message ?: "Gagal mengupload cover"
                        )
                        return@launch
                    }
                )
            }

            repository.updateBook(
                bookId = bookId,
                title = _uiState.value.title,
                author = _uiState.value.author,
                category = _uiState.value.category,
                bookCode = _uiState.value.bookCode,
                series = _uiState.value.series,
                language = _uiState.value.language,
                publisher = _uiState.value.publisher,
                cityOfPublication = _uiState.value.cityOfPublication,
                yearOfPublication = _uiState.value.yearOfPublication,
                entryDate = _uiState.value.entryDate,
                description = _uiState.value.description,
                coverUrl = coverUrl
            ).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal mengupdate buku"
                    )
                }
            )
        }
    }
}





