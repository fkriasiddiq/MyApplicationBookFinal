package com.example.myapplication.data.repository

import com.example.myapplication.data.datasource.supabase
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.gotrue.providers.builtin.OTP
import io.github.jan.supabase.gotrue.user.UserInfo
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.net.UnknownHostException

class AuthRepository {

    // --- FUNGSI SIGN IN ---
    suspend fun signIn(email: String, password: String): Result<Unit> {
        return try {
            if (email.isBlank() || password.isBlank()) {
                throw Exception("Email dan password tidak boleh kosong")
            }

            supabase.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }

            Result.success(Unit)
        } catch (e: Exception) {
            // Gunakan fungsi parseError untuk pesan yang bersih
            Result.failure(Exception(parseError(e)))
        }
    }

    // --- FUNGSI SIGN UP ---
    suspend fun signUp(email: String, password: String): Result<Unit> {
        return try {
            if (email.isBlank() || password.isBlank()) {
                throw Exception("Email dan password tidak boleh kosong")
            }

            supabase.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }

            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e("AuthRepository", "Sign up error: ${e.message}", e)
            Result.failure(Exception(parseError(e)))
        }
    }

    // --- FUNGSI RESEND VERIFICATION ---
    suspend fun resendVerificationEmail(email: String): Result<Unit> {
        return try {
            if (email.isBlank()) {
                throw Exception("Email tidak boleh kosong")
            }

            supabase.auth.signInWith(OTP) {
                this.email = email
            }

            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e("AuthRepository", "Resend verification error: ${e.message}", e)
            Result.failure(Exception(parseError(e)))
        }
    }

    // --- FUNGSI RESET PASSWORD ---
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            if (email.isBlank()) {
                throw Exception("Email tidak boleh kosong")
            }

            supabase.auth.resetPasswordForEmail(email)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    // --- FUNGSI SIGN OUT ---
    suspend fun signOut(): Result<Unit> {
        return try {
            supabase.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal keluar: ${e.message}"))
        }
    }

    // --- UTILITY ---
    fun getCurrentUser(): UserInfo? = supabase.auth.currentUserOrNull()

    fun isSignedIn(): Boolean = supabase.auth.currentUserOrNull() != null

    suspend fun isEmailVerified(): Boolean {
        return try {
            val user = supabase.auth.currentUserOrNull()
            user?.emailConfirmedAt != null
        } catch (_: Exception) {
            false
        }
    }

    /**
     * FUNGSI PENTING: Menerjemahkan error teknis menjadi pesan user-friendly.
     * Ini akan membuang URL/Header sampah dan mengambil intinya saja.
     */
    private fun parseError(e: Throwable): String {
        val message = e.message ?: "Terjadi kesalahan tidak dikenal"

        return when {
            // Kasus 1: Koneksi Internet
            e is UnknownHostException || message.contains("Unable to resolve host") ->
                "Tidak ada koneksi internet. Periksa jaringan Anda."

            e is HttpRequestTimeoutException || message.contains("timed out") ->
                "Waktu permintaan habis. Koneksi internet mungkin lambat."

            // Kasus 2: Error Spesifik Supabase/Auth
            message.contains("Invalid login credentials", ignoreCase = true) ->
                "Email atau kata sandi salah." // Pesan paling umum

            message.contains("Email not confirmed", ignoreCase = true) ||
            message.contains("email not confirmed", ignoreCase = true) ->
                "Email belum diverifikasi. Silakan cek kotak masuk Anda dan klik link konfirmasi."

            message.contains("User already registered", ignoreCase = true) ||
            message.contains("already registered", ignoreCase = true) ||
            message.contains("email address is already registered", ignoreCase = true) ||
            message.contains("user with this email already exists", ignoreCase = true) ->
                "Email ini sudah terdaftar. Silakan login atau gunakan email lain."

            message.contains("Password should be", ignoreCase = true) ->
                "Kata sandi terlalu lemah. Gunakan minimal 6 karakter."

            message.contains("Rate limit exceeded", ignoreCase = true) ->
                "Terlalu banyak percobaan. Silakan coba lagi nanti."

            // Kasus 3: Fallback (Jika error tidak dikenali)
            else -> {
                // Kita potong pesan error jika terlalu panjang (berisi URL dump)
                if (message.length > 100) "Terjadi kesalahan pada server." else message
            }
        }
    }
}