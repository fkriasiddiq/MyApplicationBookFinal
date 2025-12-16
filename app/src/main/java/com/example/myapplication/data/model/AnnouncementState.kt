package com.example.myapplication.data.model

import java.io.File

data class AnnouncementState(
    val title: String = "",
    val description: String = "",
    val attachmentFile: File? = null,
    val attachmentUrl: String? = null,
    val sendNotification: Boolean = false,
    val isScheduled: Boolean = false,
    val publicationDate: String = "",
    val isLoading: Boolean = false,
    val isUploading: Boolean = false,
    val errorMessage: String? = null
)

