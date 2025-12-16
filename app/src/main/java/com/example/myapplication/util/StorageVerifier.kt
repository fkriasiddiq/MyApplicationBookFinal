package com.example.myapplication.util

import com.example.myapplication.data.datasource.supabase
import io.github.jan.supabase.storage.storage
import io.github.jan.supabase.gotrue.auth
import android.util.Log

/**
 * Storage Verification Utility
 * Gunakan class ini untuk memverifikasi storage bucket configuration
 */
object StorageVerifier {
    
    private const val TAG = "StorageVerifier"
    private const val BUCKET_NAME = "book"
    
    /**
     * Verify storage bucket exists and accessible
     * Call this during app initialization or in debug menu
     */
    suspend fun verifyStorageBucket(): VerificationResult {
        return try {
            Log.d(TAG, "=== Starting Storage Verification ===")
            
            // Check if user is authenticated
            val currentUser = supabase.auth.currentUserOrNull()
            if (currentUser == null) {
                Log.e(TAG, "User not authenticated")
                return VerificationResult(
                    success = false,
                    message = "User tidak terautentikasi. Login terlebih dahulu.",
                    details = mapOf("authenticated" to false)
                )
            }
            Log.d(TAG, "✓ User authenticated: ${currentUser.id}")
            
            // Try to list buckets
            val buckets = try {
                supabase.storage.retrieveBuckets()
            } catch (e: Exception) {
                Log.w(TAG, "Cannot list buckets (might be permission issue): ${e.message}")
                emptyList()
            }
            
            Log.d(TAG, "Available buckets: ${buckets.map { it.id }}")
            
            // Check if 'book' bucket exists
            val bookBucket = buckets.find { it.id == BUCKET_NAME }
            if (bookBucket == null && buckets.isNotEmpty()) {
                Log.e(TAG, "Bucket '$BUCKET_NAME' not found")
                return VerificationResult(
                    success = false,
                    message = "Bucket '$BUCKET_NAME' tidak ditemukan. Buat bucket di Supabase Dashboard.",
                    details = mapOf(
                        "authenticated" to true,
                        "bucketsFound" to buckets.map { it.id },
                        "targetBucket" to BUCKET_NAME
                    )
                )
            }
            
            if (bookBucket != null) {
                Log.d(TAG, "✓ Bucket '$BUCKET_NAME' found")
                Log.d(TAG, "  - Name: ${bookBucket.name}")
                Log.d(TAG, "  - Public: ${bookBucket.public}")
                Log.d(TAG, "  - Created: ${bookBucket.createdAt}")
                
                // Try to list objects in bucket (to verify read access)
                try {
                    val objects = supabase.storage.from(BUCKET_NAME).list()
                    Log.d(TAG, "✓ Can list objects in bucket: ${objects.size} files")
                } catch (e: Exception) {
                    Log.w(TAG, "Cannot list objects (might be permission issue): ${e.message}")
                }
                
                return VerificationResult(
                    success = true,
                    message = "Storage bucket '$BUCKET_NAME' siap digunakan",
                    details = mapOf(
                        "authenticated" to true,
                        "bucketFound" to true,
                        "bucketName" to bookBucket.name,
                        "bucketPublic" to bookBucket.public,
                        "bucketId" to bookBucket.id
                    )
                )
            }
            
            // If we can't list buckets but no error, assume bucket might exist
            Log.w(TAG, "Cannot verify bucket existence (permission to list buckets may be restricted)")
            return VerificationResult(
                success = true,
                message = "Tidak dapat memverifikasi bucket (mungkin karena permission), tapi akan dicoba upload",
                details = mapOf(
                    "authenticated" to true,
                    "bucketVerified" to false,
                    "note" to "Upload attempt will reveal if bucket exists"
                )
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "Storage verification failed: ${e.message}", e)
            e.printStackTrace()
            
            return VerificationResult(
                success = false,
                message = "Verifikasi storage gagal: ${e.message}",
                details = mapOf(
                    "error" to (e.message ?: "Unknown error"),
                    "errorType" to e::class.java.simpleName
                )
            )
        }
    }
    
    /**
     * Verify upload capability by attempting a test upload
     * Use small test file to avoid wasting storage
     */
    suspend fun verifyUploadCapability(): VerificationResult {
        return try {
            Log.d(TAG, "=== Verifying Upload Capability ===")
            
            // Create small test file (1x1 transparent PNG)
            val testData = byteArrayOf(
                0x89.toByte(), 0x50.toByte(), 0x4E.toByte(), 0x47.toByte(), 0x0D.toByte(), 0x0A.toByte(), 0x1A.toByte(), 0x0A.toByte(),
                0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0D.toByte(), 0x49.toByte(), 0x48.toByte(), 0x44.toByte(), 0x52.toByte(),
                0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x01.toByte(),
                0x08.toByte(), 0x06.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x1F.toByte(), 0x15.toByte(), 0xC4.toByte(), 0x89.toByte(),
                0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x0A.toByte(), 0x49.toByte(), 0x44.toByte(), 0x41.toByte(), 0x54.toByte(),
                0x78.toByte(), 0x9C.toByte(), 0x63.toByte(), 0x00.toByte(), 0x01.toByte(), 0x00.toByte(), 0x00.toByte(), 0x05.toByte(),
                0x00.toByte(), 0x01.toByte(), 0x0D.toByte(), 0x0A.toByte(), 0x2D.toByte(), 0xB4.toByte(),
                0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00.toByte(), 0x49.toByte(), 0x45.toByte(), 0x4E.toByte(), 0x44.toByte(),
                0xAE.toByte(), 0x42.toByte(), 0x60.toByte(), 0x82.toByte()
            )
            
            val testFileName = "test_upload_${System.currentTimeMillis()}.png"
            
            Log.d(TAG, "Attempting test upload: $testFileName")
            val uploadResult = supabase.storage.from(BUCKET_NAME).upload(
                path = testFileName,
                data = testData,
                upsert = true
            )
            
            Log.d(TAG, "✓ Test upload successful: $uploadResult")
            
            // Try to delete test file (cleanup)
            try {
                supabase.storage.from(BUCKET_NAME).delete(testFileName)
                Log.d(TAG, "✓ Test file deleted")
            } catch (e: Exception) {
                Log.w(TAG, "Could not delete test file: ${e.message}")
            }
            
            return VerificationResult(
                success = true,
                message = "Upload capability verified successfully",
                details = mapOf(
                    "testFileName" to testFileName,
                    "uploadResult" to uploadResult.toString()
                )
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "Upload capability verification failed: ${e.message}", e)
            e.printStackTrace()
            
            return VerificationResult(
                success = false,
                message = "Upload verification gagal: ${e.message}",
                details = mapOf(
                    "error" to (e.message ?: "Unknown error"),
                    "errorType" to e::class.java.simpleName
                )
            )
        }
    }
    
    /**
     * Get diagnostic information
     */
    suspend fun getDiagnostics(): Map<String, Any> {
        return try {
            val diagnostics = mutableMapOf<String, Any>()
            
            // User info
            val currentUser = supabase.auth.currentUserOrNull()
            diagnostics["authenticated"] = currentUser != null
            diagnostics["userId"] = currentUser?.id ?: "null"
            
            // Bucket info
            try {
                val buckets = supabase.storage.retrieveBuckets()
                diagnostics["bucketsAvailable"] = buckets.map { it.id }
                diagnostics["bucketCount"] = buckets.size
                
                val bookBucket = buckets.find { it.id == BUCKET_NAME }
                if (bookBucket != null) {
                    diagnostics["bookBucket"] = mapOf(
                        "id" to bookBucket.id,
                        "name" to bookBucket.name,
                        "public" to bookBucket.public,
                        "createdAt" to bookBucket.createdAt.toString()
                    )
                }
            } catch (e: Exception) {
                diagnostics["bucketListError"] = e.message ?: "Unknown error"
            }
            
            diagnostics
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Unknown error"))
        }
    }
}

data class VerificationResult(
    val success: Boolean,
    val message: String,
    val details: Map<String, Any>
)
