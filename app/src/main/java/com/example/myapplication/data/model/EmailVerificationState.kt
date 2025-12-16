package com.example.myapplication.data.model

data class EmailVerificationState(
    val email: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val canResend: Boolean = true,
    val isResendSuccess: Boolean = false
)

