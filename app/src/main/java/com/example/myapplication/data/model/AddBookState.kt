package com.example.myapplication.data.model

import java.io.File

data class AddBookState(
    val coverImageFile: File? = null,
    val coverImageUri: String? = null,
    val title: String = "",
    val author: String = "",
    val category: String = "",
    val bookCode: String = "",
    val series: String = "",
    val language: String = "",
    val publisher: String = "",
    val cityOfPublication: String = "",
    val yearOfPublication: String = "",
    val entryDate: String = "",
    val description: String = "",
    val isLoading: Boolean = false,
    val isUploading: Boolean = false,
    val errorMessage: String? = null
)

