package com.example.myapplication.data.repository

import com.example.myapplication.data.config.SupabaseConfig
import com.example.myapplication.data.datasource.supabase
import com.example.myapplication.data.model.DamageReport
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import java.io.File

class DamageReportRepository {
    suspend fun getAllDamageReports(): Result<List<DamageReport>> {
        return try {
            val reports = supabase.from("damage_reports")
                .select {
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<DamageReport>()
            Result.success(reports)
        } catch (e: Throwable) {
            android.util.Log.e("DamageReportRepository", "Get damage reports error: ${e.message}", e)
            Result.failure(Exception("Gagal mengambil laporan kerusakan: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun uploadProofImage(file: File): Result<String> {
        return try {
            val fileName = "damage_proof_${System.currentTimeMillis()}_${file.name}"
            val fileBytes = file.readBytes()
            supabase.storage.from("book").upload(fileName, fileBytes, upsert = true)
            val publicUrl = "${SupabaseConfig.SUPABASE_URL}/storage/v1/object/public/book/$fileName"
            Result.success(publicUrl)
        } catch (e: Throwable) {
            android.util.Log.e("DamageReportRepository", "Upload proof image error: ${e.message}", e)
            Result.failure(Exception("Gagal mengupload bukti: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun addDamageReport(
        bookTitle: String,
        bookAuthor: String,
        bookCategory: String,
        bookCode: String,
        damageCategory: String,
        damageDetails: String,
        proofImageUrl: String?,
        adminName: String
    ): Result<Unit> {
        return try {
            supabase.from("damage_reports").insert(
                mapOf(
                    "book_title" to bookTitle,
                    "book_author" to bookAuthor,
                    "book_category" to bookCategory,
                    "book_code" to bookCode,
                    "damage_category" to damageCategory,
                    "damage_details" to damageDetails,
                    "proof_image_url" to proofImageUrl,
                    "admin_name" to adminName
                )
            )
            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e("DamageReportRepository", "Add damage report error: ${e.message}", e)
            Result.failure(Exception("Gagal menambahkan laporan kerusakan: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun getDamageReportById(reportId: Int): Result<DamageReport> {
        return try {
            val reports = supabase.from("damage_reports")
                .select {
                    filter {
                        eq("id", reportId)
                    }
                }
                .decodeList<DamageReport>()
            
            if (reports.isEmpty()) {
                Result.failure(Exception("Laporan kerusakan tidak ditemukan"))
            } else {
                Result.success(reports.first())
            }
        } catch (e: Throwable) {
            android.util.Log.e("DamageReportRepository", "Get damage report by id error: ${e.message}", e)
            Result.failure(Exception("Gagal mengambil detail laporan: ${e.message ?: "Unknown error"}"))
        }
    }
}

