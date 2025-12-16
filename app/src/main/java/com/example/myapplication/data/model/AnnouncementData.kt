package com.example.myapplication.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnnouncementData(
    val id: Int? = null,
    val title: String = "",
    val description: String = "",
    @SerialName("publication_date") val publicationDate: String = "",
    @SerialName("attachment_url") val attachmentUrl: String? = null,
    @SerialName("send_notification") val sendNotification: Boolean = false,
    @SerialName("is_scheduled") val isScheduled: Boolean = false,
    @SerialName("view_count") val viewCount: Int = 0,
    @SerialName("attachment_count") val attachmentCount: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)





