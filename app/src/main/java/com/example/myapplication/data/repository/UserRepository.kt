package com.example.myapplication.data.repository

import com.example.myapplication.data.config.SupabaseConfig
import com.example.myapplication.data.datasource.supabase
import com.example.myapplication.data.model.UserProfile
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.Serializable
import java.io.File
import kotlinx.datetime.Clock

// Data class untuk database user_profiles (tanpa email)
@Serializable
private data class UserProfileDb(
    val id: String,
    val admin_id: String? = null,
    val username: String? = null,
    val profile_picture_url: String? = null
)

class UserRepository {
    suspend fun getCurrentUser(): UserProfile? {
        return try {
            val authUser = supabase.auth.currentUserOrNull()
            authUser?.let {
                // Ambil data dari user_profiles table
                val profilePictureUrl = try {
                    val profiles = supabase.from("user_profiles")
                        .select {
                            filter {
                                eq("id", it.id)
                            }
                        }
                        .decodeList<UserProfileDb>()
                    
                    if (profiles.isNotEmpty()) {
                        val dbProfile = profiles.first()
                        android.util.Log.d("UserRepository", "Profile from DB: $dbProfile")
                        
                        // Kombinasi: email dari auth.users + data dari user_profiles
                        return UserProfile(
                            id = it.id,
                            email = it.email,
                            adminId = dbProfile.admin_id,
                            username = dbProfile.username ?: it.email?.substringBefore("@") ?: "Admin",
                            profilePictureUrl = dbProfile.profile_picture_url
                        )
                    }
                    null
                } catch (e: Exception) {
                    android.util.Log.w("UserRepository", "Failed to get profile from database: ${e.message}")
                    null
                }
                
                // Fallback ke metadata jika tidak ada di database
                val metadata = it.userMetadata ?: emptyMap()
                UserProfile(
                    id = it.id,
                    email = it.email,
                    adminId = metadata["admin_id"] as? String,
                    username = (metadata["username"] as? String) ?: it.email?.substringBefore("@") ?: "Admin",
                    profilePictureUrl = profilePictureUrl ?: (metadata["profile_picture_url"] as? String)
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "Get current user error: ${e.message}", e)
            null
        }
    }

    suspend fun updateUserProfile(
        adminId: String? = null,
        username: String? = null
    ): Result<Unit> {
        return try {
            val currentUser = supabase.auth.currentUserOrNull()
            if (currentUser == null) {
                return Result.failure(Exception("User tidak ditemukan"))
            }

            val currentMetadata = currentUser.userMetadata ?: emptyMap<String, Any>()
            val updatedMetadata = currentMetadata.toMutableMap()
            
            adminId?.let { updatedMetadata["admin_id"] = it }
            username?.let { updatedMetadata["username"] = it }

            val jsonBuilder = buildJsonObject {
                updatedMetadata.forEach { (key, value) ->
                    when (value) {
                        is String -> put(key, value)
                        is Number -> put(key, value.toString())
                        is Boolean -> put(key, value.toString())
                        else -> put(key, value.toString())
                    }
                }
            }

            supabase.auth.updateUser {
                this.data = jsonBuilder
            }

            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "Update user profile error: ${e.message}", e)
            Result.failure(Exception("Gagal mengupdate profil: ${e.message ?: "Unknown error"}"))
        }
    }

    /**
     * Fix corrupted user metadata
     * Call this ONCE to clean up escaped email in user_metadata
     */
    suspend fun fixUserMetadata(): Result<Unit> {
        return try {
            val currentUser = supabase.auth.currentUserOrNull()
            if (currentUser == null) {
                return Result.failure(Exception("User tidak ditemukan"))
            }

            android.util.Log.e("UserRepository", "=== FIXING USER METADATA ===")
            android.util.Log.e("UserRepository", "Current metadata: ${currentUser.userMetadata}")
            
            // Clear all user metadata and rebuild with clean data
            val cleanMetadata = buildJsonObject {
                // Only set essential fields
                put("email", currentUser.email ?: "")
            }

            supabase.auth.updateUser {
                this.data = cleanMetadata
            }

            android.util.Log.e("UserRepository", "User metadata fixed successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "Fix metadata error: ${e.message}", e)
            Result.failure(Exception("Gagal fix metadata: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun uploadProfilePicture(file: File): Result<String> {
        println("=== REPOSITORY UPLOAD CALLED ===")
        android.util.Log.e("REPO_UPLOAD", "=== REPOSITORY UPLOAD CALLED ===")
        android.util.Log.wtf("REPO_UPLOAD", "File: ${file.absolutePath}")
        android.util.Log.wtf("REPO_UPLOAD", "File exists: ${file.exists()}")
        android.util.Log.wtf("REPO_UPLOAD", "File size: ${file.length()} bytes")
        
        return try {
            println("TRY BLOCK STARTED")
            android.util.Log.wtf("REPO_UPLOAD", "TRY BLOCK STARTED")
            
            // Validasi file
            if (!file.exists()) {
                println("FILE NOT EXISTS")
                android.util.Log.wtf("REPO_UPLOAD", "FILE NOT EXISTS")
                return Result.failure(Exception("File tidak ditemukan"))
            }
            
            if (file.length() == 0L) {
                println("FILE EMPTY")
                android.util.Log.wtf("REPO_UPLOAD", "FILE EMPTY")
                return Result.failure(Exception("File kosong"))
            }
            
            // Validasi file size (max 5MB)
            val maxSize = 5 * 1024 * 1024 // 5MB
            if (file.length() > maxSize) {
                println("FILE TOO LARGE")
                android.util.Log.wtf("REPO_UPLOAD", "FILE TOO LARGE")
                return Result.failure(Exception("Ukuran file terlalu besar. Maksimal 5MB"))
            }
            
            println("VALIDATION PASSED")
            android.util.Log.wtf("REPO_UPLOAD", "VALIDATION PASSED")
            
            // Generate unique file name
            val timestamp = System.currentTimeMillis()
            val fileExtension = file.name.substringAfterLast('.', "jpg")
            val fileName = "profile_${timestamp}.${fileExtension}"
            println("Generated filename: $fileName")
            android.util.Log.wtf("REPO_UPLOAD", "Generated filename: $fileName")
            android.util.Log.e("UserRepository", "Original file name: ${file.name}")
            
            val fileBytes = file.readBytes()
            android.util.Log.e("UserRepository", "File read successfully, size: ${fileBytes.size} bytes")
            
            // LANGSUNG UPLOAD TANPA VALIDASI AUTH - Auth handled by Supabase internally
            var uploadSuccess = false
            var lastError: Throwable? = null
            var retryCount = 0
            val maxRetries = 3
            
            while (!uploadSuccess && retryCount < maxRetries) {
                try {
                    retryCount++
                    android.util.Log.e("UserRepository", "Upload attempt $retryCount of $maxRetries")
                    
                    // FORCE REFRESH SESSION SEBELUM UPLOAD
                    try {
                        android.util.Log.e("UserRepository", "=== REFRESHING SESSION ===")
                        val currentSession = supabase.auth.currentSessionOrNull()
                        
                        if (currentSession != null) {
                            // Check if token will expire soon (within 5 minutes)
                            val expiresAt = currentSession.expiresAt
                            val now = Clock.System.now()
                            
                            if (expiresAt != null) {
                                val timeUntilExpiry = (expiresAt.epochSeconds - now.epochSeconds)
                                android.util.Log.e("UserRepository", "Token expires in: $timeUntilExpiry seconds")
                                
                                if (timeUntilExpiry < 300) { // Less than 5 minutes
                                    android.util.Log.e("UserRepository", "Token expired or expiring soon, refreshing...")
                                    supabase.auth.refreshCurrentSession()
                                    android.util.Log.e("UserRepository", "Session refreshed successfully")
                                } else {
                                    android.util.Log.e("UserRepository", "Token still valid for $timeUntilExpiry seconds")
                                }
                            } else {
                                android.util.Log.e("UserRepository", "No expiry time, refreshing to be safe...")
                                supabase.auth.refreshCurrentSession()
                                android.util.Log.e("UserRepository", "Session refreshed successfully")
                            }
                        } else {
                            android.util.Log.e("UserRepository", "No session found!")
                            throw Exception("Sesi login tidak ditemukan. Silakan login kembali.")
                        }
                        
                        // Log updated auth state
                        val updatedUser = supabase.auth.currentUserOrNull()
                        val updatedSession = supabase.auth.currentSessionOrNull()
                        android.util.Log.e("UserRepository", "After refresh - User: ${updatedUser?.id}")
                        android.util.Log.e("UserRepository", "After refresh - Token length: ${updatedSession?.accessToken?.length ?: 0}")
                    } catch (e: Exception) {
                        android.util.Log.e("UserRepository", "Error refreshing session: ${e.message}")
                        throw Exception("Gagal refresh sesi. Silakan login kembali.")
                    }
                    
                    android.util.Log.e("UserRepository", "Attempting to upload to storage bucket 'book'")
                    android.util.Log.e("UserRepository", "File name: $fileName")
                    android.util.Log.e("UserRepository", "File size: ${fileBytes.size} bytes")
                    
                    android.util.Log.e("UserRepository", "About to call supabase.storage.from('book').upload")
                    
                    // Upload file
                    val uploadResult = supabase.storage.from("book").upload(
                        path = fileName,
                        data = fileBytes,
                        upsert = true
                    )
                    
                    android.util.Log.e("UserRepository", "Upload result: $uploadResult")
                    android.util.Log.e("UserRepository", "SUCCESS: File uploaded successfully to storage")
                    
                    uploadSuccess = true
                    
                } catch (uploadError: Throwable) {
                    lastError = uploadError
                    android.util.Log.e("UserRepository", "=== STORAGE UPLOAD ERROR (Attempt $retryCount) ===")
                    android.util.Log.e("UserRepository", "Error class: ${uploadError::class.java.name}")
                    android.util.Log.e("UserRepository", "Error message: ${uploadError.message}")
                    android.util.Log.e("UserRepository", "Error toString: ${uploadError.toString()}")
                    android.util.Log.e("UserRepository", "Error cause: ${uploadError.cause}")
                    android.util.Log.e("UserRepository", "Error cause message: ${uploadError.cause?.message}")
                    android.util.Log.e("UserRepository", "Error localizedMessage: ${uploadError.localizedMessage}")
                    
                    // Try to extract response body from BadRequestRestException
                    try {
                        val errorClass = uploadError::class.java
                        android.util.Log.e("UserRepository", "Error class full name: ${errorClass.name}")
                        android.util.Log.e("UserRepository", "Error superclass: ${errorClass.superclass?.name}")
                        
                        // Try to access response property if it exists
                        try {
                            val responseField = errorClass.getDeclaredField("response")
                            responseField.isAccessible = true
                            val response = responseField.get(uploadError)
                            android.util.Log.e("UserRepository", "Response object: $response")
                        } catch (e: Exception) {
                            android.util.Log.e("UserRepository", "Could not access response field: ${e.message}")
                        }
                        
                        // Print all fields
                        errorClass.declaredFields.forEach { field ->
                            try {
                                field.isAccessible = true
                                val value = field.get(uploadError)
                                android.util.Log.e("UserRepository", "Field ${field.name}: $value")
                            } catch (e: Exception) {
                                android.util.Log.e("UserRepository", "Could not read field ${field.name}: ${e.message}")
                            }
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("UserRepository", "Error inspecting exception: ${e.message}")
                    }
                    
                    android.util.Log.e("UserRepository", "Stack trace:")
                    uploadError.printStackTrace()
                    
                    // Extract detailed error information
                    val errorDetails = extractDetailedError(uploadError)
                    android.util.Log.e("UserRepository", "Extracted error details: $errorDetails")
                    
                    // Check if we should retry
                    if (retryCount < maxRetries && isRetriableError(uploadError)) {
                        android.util.Log.e("UserRepository", "Error is retriable, waiting before retry...")
                        kotlinx.coroutines.delay(1000L * retryCount) // Exponential backoff
                    } else {
                        android.util.Log.e("UserRepository", "Error is not retriable or max retries reached")
                        throw Exception("Upload failed: $errorDetails", uploadError)
                    }
                }
            }
            
            if (!uploadSuccess) {
                val errorMsg = extractDetailedError(lastError)
                android.util.Log.e("UserRepository", "All upload attempts failed. Last error: $errorMsg")
                throw Exception("Upload failed after $maxRetries attempts: $errorMsg", lastError)
            }
            
            val publicUrl = "${SupabaseConfig.SUPABASE_URL}/storage/v1/object/public/book/$fileName"
            android.util.Log.e("UserRepository", "Public URL: $publicUrl")
            android.util.Log.e("UserRepository", "Returning Result.success with URL")
            
            Result.success(publicUrl)
            
        } catch (e: Throwable) {
            android.util.Log.e("UserRepository", "=== UPLOAD PROFILE PICTURE ERROR ===")
            android.util.Log.e("UserRepository", "Error class: ${e::class.java.name}")
            android.util.Log.e("UserRepository", "Error message: ${e.message}")
            android.util.Log.e("UserRepository", "Error toString: ${e.toString()}")
            android.util.Log.e("UserRepository", "Error cause: ${e.cause}")
            android.util.Log.e("UserRepository", "Error cause message: ${e.cause?.message}")
            android.util.Log.e("UserRepository", "Error localizedMessage: ${e.localizedMessage}")
            android.util.Log.e("UserRepository", "Stack trace:")
            e.printStackTrace()
            
            val errorMessage = extractDetailedError(e)
            android.util.Log.e("UserRepository", "Final error message: $errorMessage")
            
            Result.failure(Exception("Gagal mengupload foto profil: $errorMessage", e))
        }
    }
    
    private fun extractDetailedError(error: Throwable?): String {
        if (error == null) return "Unknown error (null exception)"
        
        return try {
            // Try to get error message from various sources
            val directMessage = error.message
            val causeMessage = error.cause?.message
            val errorString = error.toString()
            val className = error::class.java.simpleName
            
            android.util.Log.d("UserRepository", "Extracting error - Direct: $directMessage, Cause: $causeMessage, String: $errorString, Class: $className")
            
            when {
                // Check for token expired
                errorString.contains("expired", ignoreCase = true) ||
                errorString.contains("Token expires at", ignoreCase = true) ||
                causeMessage?.contains("expired", ignoreCase = true) == true -> {
                    "Token autentikasi kadaluarsa. Silakan login kembali"
                }
                
                // Check for empty/unknown error from Supabase
                errorString.contains("Unknown error ()") ||
                (directMessage?.contains("Unknown error") == true && directMessage.contains("()")) -> {
                    "Token autentikasi tidak valid atau kadaluarsa. Silakan login kembali"
                }
                
                // Check if it's a network error
                errorString.contains("UnknownHostException", ignoreCase = true) ||
                errorString.contains("ConnectException", ignoreCase = true) ||
                errorString.contains("SocketTimeoutException", ignoreCase = true) -> {
                    "Koneksi internet bermasalah. Periksa koneksi Anda"
                }
                
                // Check if it's an authentication error
                errorString.contains("401", ignoreCase = true) ||
                errorString.contains("Unauthorized", ignoreCase = true) ||
                errorString.contains("auth", ignoreCase = true) -> {
                    "Sesi autentikasi bermasalah. Silakan login kembali"
                }
                
                // Check if it's a permission error
                errorString.contains("403", ignoreCase = true) ||
                errorString.contains("Forbidden", ignoreCase = true) ||
                errorString.contains("permission", ignoreCase = true) -> {
                    "Tidak ada izin untuk mengupload. Hubungi administrator"
                }
                
                // Check if it's a bucket error
                errorString.contains("bucket", ignoreCase = true) ||
                errorString.contains("not found", ignoreCase = true) -> {
                    "Storage tidak ditemukan. Hubungi administrator"
                }
                
                // Check if it's a file size error
                errorString.contains("size", ignoreCase = true) ||
                errorString.contains("too large", ignoreCase = true) -> {
                    "Ukuran file terlalu besar"
                }
                
                // Use direct message if available and meaningful
                !directMessage.isNullOrBlank() && directMessage.length > 3 -> directMessage
                
                // Use cause message if available
                !causeMessage.isNullOrBlank() && causeMessage.length > 3 -> causeMessage
                
                // Try to extract from toString
                errorString.contains(":") -> {
                    val extracted = errorString.substringAfter(":").substringBefore("\n").trim()
                    if (extracted.isNotBlank() && extracted.length > 3) extracted
                    else "Error saat upload: $className"
                }
                
                // Last resort - use class name
                className.isNotBlank() -> "Error saat upload: $className"
                
                else -> "Error tidak diketahui saat upload. Coba lagi"
            }
        } catch (ex: Exception) {
            android.util.Log.e("UserRepository", "Error while extracting error details: ${ex.message}")
            "Error saat upload. Coba lagi"
        }
    }
    
    private fun isRetriableError(error: Throwable): Boolean {
        val errorString = error.toString()
        return errorString.contains("timeout", ignoreCase = true) ||
               errorString.contains("connection", ignoreCase = true) ||
               errorString.contains("network", ignoreCase = true) ||
               errorString.contains("socket", ignoreCase = true)
    }

    suspend fun updateProfilePicture(profilePictureUrl: String): Result<Unit> {
        return try {
            android.util.Log.d("UserRepository", "Starting profile picture URL update...")
            android.util.Log.d("UserRepository", "Profile picture URL: $profilePictureUrl")
            
            val currentUser = supabase.auth.currentUserOrNull()
            if (currentUser == null) {
                android.util.Log.e("UserRepository", "Current user is null")
                return Result.failure(Exception("User tidak ditemukan"))
            }

            android.util.Log.d("UserRepository", "Current user ID: ${currentUser.id}")
            android.util.Log.d("UserRepository", "Current metadata: ${currentUser.userMetadata}")

            val currentMetadata = currentUser.userMetadata ?: emptyMap<String, Any>()
            val updatedMetadata = currentMetadata.toMutableMap()
            updatedMetadata["profile_picture_url"] = profilePictureUrl

            android.util.Log.d("UserRepository", "Updated metadata map: $updatedMetadata")

            // Build JSON object dengan semua metadata
            val jsonBuilder = buildJsonObject {
                updatedMetadata.forEach { (key, value) ->
                    when (value) {
                        is String -> put(key, value)
                        is Number -> put(key, value.toString())
                        is Boolean -> put(key, value.toString())
                        else -> put(key, value.toString())
                    }
                }
            }

            android.util.Log.d("UserRepository", "JSON builder created: $jsonBuilder")

            // Update user metadata
            val updatedUser = supabase.auth.updateUser {
                this.data = jsonBuilder
            }

            android.util.Log.d("UserRepository", "User updated successfully")
            android.util.Log.d("UserRepository", "Updated user ID: ${updatedUser.id}")
            android.util.Log.d("UserRepository", "Updated user metadata: ${updatedUser.userMetadata}")
            android.util.Log.d("UserRepository", "Profile picture URL in metadata: ${updatedUser.userMetadata?.get("profile_picture_url")}")

            // Update juga ke tabel user_profiles untuk persistensi yang lebih baik
            try {
                android.util.Log.d("UserRepository", "Updating user_profiles table...")
                android.util.Log.d("UserRepository", "User ID: ${currentUser.id}")
                android.util.Log.d("UserRepository", "Profile picture URL to save: $profilePictureUrl")
                
                // Cek dulu apakah record sudah ada menggunakan count
                val response = supabase.from("user_profiles")
                    .select {
                        filter {
                            eq("id", currentUser.id)
                        }
                        count(Count.EXACT)
                    }
                
                val existingCount = response.countOrNull() ?: 0
                android.util.Log.d("UserRepository", "Existing profiles count: $existingCount")
                
                if (existingCount > 0) {
                    // Update existing record
                    val updateData = buildJsonObject {
                        put("profile_picture_url", profilePictureUrl)
                        put("updated_at", "now()")
                    }
                    
                    supabase.from("user_profiles").update(updateData) {
                        filter {
                            eq("id", currentUser.id)
                        }
                    }
                    android.util.Log.d("UserRepository", "user_profiles table updated successfully")
                } else {
                    // Insert new record
                    val username = (currentMetadata["username"] as? String) 
                        ?: currentUser.email?.substringBefore("@") 
                        ?: "Admin"
                    
                    val insertData = buildJsonObject {
                        put("id", currentUser.id)
                        put("username", username)
                        put("profile_picture_url", profilePictureUrl)
                    }
                    
                    supabase.from("user_profiles").insert(insertData)
                    android.util.Log.d("UserRepository", "user_profiles record created successfully")
                }
                
                android.util.Log.d("UserRepository", "Profile picture URL saved to database successfully")
            } catch (e: Exception) {
                android.util.Log.e("UserRepository", "Failed to update user_profiles table: ${e.message}", e)
                e.printStackTrace()
            }

            // Refresh session untuk memastikan metadata ter-update di local
            try {
                supabase.auth.refreshCurrentSession()
                android.util.Log.d("UserRepository", "Session refreshed successfully")
                val refreshedUser = supabase.auth.currentUserOrNull()
                android.util.Log.d("UserRepository", "Refreshed user metadata: ${refreshedUser?.userMetadata}")
            } catch (e: Exception) {
                android.util.Log.w("UserRepository", "Failed to refresh session: ${e.message}", e)
            }

            // Verifikasi bahwa URL sudah tersimpan
            val verifyUser = supabase.auth.currentUserOrNull()
            android.util.Log.d("UserRepository", "Verification - Current user metadata: ${verifyUser?.userMetadata}")
            android.util.Log.d("UserRepository", "Verification - Profile picture URL: ${verifyUser?.userMetadata?.get("profile_picture_url")}")

            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "Update profile picture error: ${e.message}", e)
            e.printStackTrace()
            Result.failure(Exception("Gagal mengupdate foto profil: ${e.message ?: "Unknown error"}"))
        }
    }
}

