package com.example.myapplication.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DamageReport(
    val id: Int? = null,
    @SerialName("book_title") val bookTitle: String = "",
    @SerialName("book_author") val bookAuthor: String = "",
    @SerialName("book_category") val bookCategory: String = "",
    @SerialName("book_code") val bookCode: String = "",
    @SerialName("damage_category") val damageCategory: String = "",
    @SerialName("damage_details") val damageDetails: String = "",
    @SerialName("proof_image_url") val proofImageUrl: String? = null,
    @SerialName("admin_name") val adminName: String = "",
    @SerialName("created_at") val createdAt: String = ""
)



