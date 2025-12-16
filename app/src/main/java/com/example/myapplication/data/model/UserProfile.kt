package com.example.myapplication.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String,
    val email: String? = null,
    @SerialName("admin_id") val adminId: String? = null,
    val username: String? = null,
    @SerialName("profile_picture_url") val profilePictureUrl: String? = null
)





