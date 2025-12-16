package com.example.myapplication.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Book(
    val id: Int? = null,
    @SerialName("cover_url") val coverUrl: String? = null,
    val title: String = "",
    val author: String = "",
    val category: String = "",
    @SerialName("book_code") val bookCode: String = "",
    val series: String = "",
    val language: String = "",
    val publisher: String = "",
    @SerialName("city_of_publication") val cityOfPublication: String = "",
    @SerialName("year_of_publication") val yearOfPublication: String = "",
    @SerialName("entry_date") val entryDate: String = "",
    val description: String = ""
)

