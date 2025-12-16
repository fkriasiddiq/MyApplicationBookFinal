package com.example.myapplication.data.repository

import com.example.myapplication.data.datasource.supabase
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email

class SignInRepository {
    suspend fun signIn(email: String, password: String): Result<Unit> {
        return try {
            if (email.isBlank() || password.isBlank()) {
                return Result.failure(Exception("Email dan password tidak boleh kosong"))
            }
            
            android.util.Log.d("SignInRepository", "Attempting sign in for: $email")
            
            supabase.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            
            // Verify login success
            android.util.Log.d("SignInRepository", "Sign in API call completed")
            val user = supabase.auth.currentUserOrNull()
            val session = supabase.auth.currentSessionOrNull()
            
            android.util.Log.d("SignInRepository", "Post-login verification:")
            android.util.Log.d("SignInRepository", "  User: ${user?.id}")
            android.util.Log.d("SignInRepository", "  Email: ${user?.email}")
            android.util.Log.d("SignInRepository", "  Session exists: ${session != null}")
            android.util.Log.d("SignInRepository", "  Access token exists: ${session?.accessToken != null}")
            
            if (user == null || session == null) {
                android.util.Log.e("SignInRepository", "WARNING: Login succeeded but user/session is null!")
                return Result.failure(Exception("Login berhasil tapi session tidak tersimpan. Coba lagi"))
            }
            
            android.util.Log.d("SignInRepository", "✓ Sign in successful and verified")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("SignInRepository", "Sign in failed: ${e.message}", e)
            android.util.Log.e("SignInRepository", "Error type: ${e::class.java.simpleName}")
            
            // Extract user-friendly error message
            val errorMessage = when {
                // Invalid credentials - MOST COMMON
                e.message?.contains("Invalid login credentials", ignoreCase = true) == true ||
                e.message?.contains("invalid_grant", ignoreCase = true) == true ||
                e.message?.contains("Invalid email or password", ignoreCase = true) == true ||
                e.message?.contains("400", ignoreCase = true) == true -> {
                    "Email atau password salah"
                }
                
                // Email not confirmed
                e.message?.contains("Email not confirmed", ignoreCase = true) == true -> {
                    "Email belum dikonfirmasi. Cek inbox email Anda"
                }
                
                // User not found
                e.message?.contains("User not found", ignoreCase = true) == true -> {
                    "Akun tidak ditemukan. Silakan daftar terlebih dahulu"
                }
                
                // Network errors
                e.message?.contains("Unable to resolve host", ignoreCase = true) == true ||
                e.message?.contains("timeout", ignoreCase = true) == true ||
                e.message?.contains("network", ignoreCase = true) == true -> {
                    "Koneksi internet bermasalah"
                }
                
                // Rate limit
                e.message?.contains("rate limit", ignoreCase = true) == true ||
                e.message?.contains("too many", ignoreCase = true) == true -> {
                    "Terlalu banyak percobaan. Tunggu sebentar"
                }
                
                // Default
                else -> "Email atau password salah"
            }
            
            Result.failure(Exception(errorMessage))
        }
    }
    
    suspend fun signUp(email: String, password: String): Result<Unit> {
        return try {
            if (email.isBlank() || password.isBlank()) {
                return Result.failure(Exception("Email dan password tidak boleh kosong"))
            }
            
            supabase.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal melakukan sign up: ${e.message}"))
        }
    }
    
    suspend fun signOut(): Result<Unit> {
        return try {
            supabase.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal melakukan sign out: ${e.message}"))
        }
    }
    
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            if (email.isBlank()) {
                return Result.failure(Exception("Email tidak boleh kosong"))
            }
            
            supabase.auth.resetPasswordForEmail(email)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengirim email reset password: ${e.message}"))
        }
    }
    
    fun getCurrentUser() = supabase.auth.currentUserOrNull()
    
    suspend fun isSignedIn(): Boolean {
        return try {
            // Coba load session dari storage terlebih dahulu
            val session = supabase.auth.currentSessionOrNull()
            if (session != null) {
                val user = session.user
                if (user != null) {
                    // Cek apakah session masih valid dengan memeriksa expiry
                    val expiresAt = session.expiresAt
                    if (expiresAt != null) {
                        val currentTime = kotlinx.datetime.Clock.System.now()
                        if (expiresAt > currentTime) {
                            android.util.Log.d("SignInRepository", "Session valid, user: ${user.email}")
                            return true
                        } else {
                            // Session expired, coba refresh
                            android.util.Log.d("SignInRepository", "Session expired, trying to refresh")
                            try {
                                supabase.auth.refreshCurrentSession()
                                val refreshedSession = supabase.auth.currentSessionOrNull()
                                val refreshedUser = refreshedSession?.user
                                return refreshedUser != null
                            } catch (refreshError: Exception) {
                                android.util.Log.e("SignInRepository", "Failed to refresh session: ${refreshError.message}")
                                return false
                            }
                        }
                    } else {
                        // No expiry info, assume valid
                        return true
                    }
                }
            }
            android.util.Log.d("SignInRepository", "No session found")
            false
        } catch (e: Exception) {
            android.util.Log.e("SignInRepository", "Check session error: ${e.message}", e)
            false
        }
    }
}

