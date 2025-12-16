package com.example.myapplication.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Book
import com.example.myapplication.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SearchState(
    val books: List<Book> = emptyList(),
    val allBooks: List<Book> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SearchViewModel(
    private val repository: BookRepository = BookRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchState())
    val uiState: StateFlow<SearchState> = _uiState.asStateFlow()

    init {
        loadBooks()
    }

    private fun loadBooks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            repository.getAllBooks().fold(
                onSuccess = { books ->
                    _uiState.value = _uiState.value.copy(
                        allBooks = books,
                        books = books,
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

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        filterBooks()
    }

    fun clearCategoryFilter() {
        _uiState.value = _uiState.value.copy(selectedCategory = "")
        filterBooks()
    }

    fun showCategoryFilter() {
    }

    private fun filterBooks() {
        val query = _uiState.value.searchQuery.lowercase().trim()
        val category = _uiState.value.selectedCategory

        val filtered = _uiState.value.allBooks.filter { book ->
            val matchesQuery = query.isEmpty() || book.title.lowercase().contains(query) ||
                    book.author.lowercase().contains(query)
            val matchesCategory = category.isEmpty() || book.category.equals(category, ignoreCase = true)

            matchesQuery && matchesCategory
        }

        _uiState.value = _uiState.value.copy(books = filtered)
    }

    fun setCategoryFilter(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        filterBooks()
    }
}





