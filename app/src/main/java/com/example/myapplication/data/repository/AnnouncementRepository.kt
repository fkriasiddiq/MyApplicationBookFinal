package com.example.myapplication.data.repository

import com.example.myapplication.data.datasource.supabase
import com.example.myapplication.data.model.AnnouncementData
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import java.io.File

class AnnouncementRepository {

    suspend fun getAllAnnouncements(): Result<List<AnnouncementData>> {
        return try {
            val announcements = supabase.from("announcements")
                .select {
                    order("publication_date", Order.DESCENDING)
                }
                .decodeList<AnnouncementData>()

            Result.success(announcements)
        } catch (e: Throwable) {
            android.util.Log.e("AnnouncementRepository", "Get announcements error: ${e.message}", e)
            Result.failure(Exception("Gagal mengambil pengumuman: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun addAnnouncement(
        title: String,
        description: String,
        publicationDate: String,
        attachmentUrl: String?,
        sendNotification: Boolean,
        isScheduled: Boolean
    ): Result<Unit> {
        return try {
            val announcement = AnnouncementData(
                title = title,
                description = description,
                publicationDate = publicationDate,
                attachmentUrl = attachmentUrl,
                sendNotification = sendNotification,
                isScheduled = isScheduled,
                viewCount = 0,
                attachmentCount = if (attachmentUrl != null) 1 else 0
            )

            supabase.from("announcements").insert(announcement)
            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e("AnnouncementRepository", "Add announcement error: ${e.message}", e)
            Result.failure(Exception("Gagal menambahkan pengumuman: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun updateAnnouncement(
        id: Int,
        title: String,
        description: String,
        publicationDate: String,
        attachmentUrl: String?,
        sendNotification: Boolean,
        isScheduled: Boolean
    ): Result<Unit> {
        return try {
            val announcement = AnnouncementData(
                id = id,
                title = title,
                description = description,
                publicationDate = publicationDate,
                attachmentUrl = attachmentUrl,
                sendNotification = sendNotification,
                isScheduled = isScheduled,
                attachmentCount = if (attachmentUrl != null) 1 else 0
            )

            supabase.from("announcements").update(announcement) {
                filter {
                    eq("id", id)
                }
            }
            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e(
                "AnnouncementRepository",
                "Update announcement error: ${e.message}",
                e
            )
            Result.failure(Exception("Gagal mengupdate pengumuman: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun deleteAnnouncement(id: Int): Result<Unit> {
        return try {
            supabase.from("announcements").delete {
                filter {
                    eq("id", id)
                }
            }
            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e(
                "AnnouncementRepository",
                "Delete announcement error: ${e.message}",
                e
            )
            Result.failure(Exception("Gagal menghapus pengumuman: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun uploadAttachment(file: File): Result<String> {
        return try {
            val fileName = "announcement_${System.currentTimeMillis()}_${file.name}"
            val fileBytes = file.readBytes()

            // PERBAIKAN 2: Pastikan import io.github.jan.supabase.storage.storage ada di atas
            supabase.storage.from("book").upload(fileName, fileBytes, upsert = true)

            val publicUrl =
                "${com.example.myapplication.data.config.SupabaseConfig.SUPABASE_URL}/storage/v1/object/public/book/$fileName"
            Result.success(publicUrl)
        } catch (e: Throwable) {
            android.util.Log.e("AnnouncementRepository", "Upload attachment error: ${e.message}", e)
            Result.failure(Exception("Gagal mengupload file: ${e.message ?: "Unknown error"}"))
        }
    }
}




