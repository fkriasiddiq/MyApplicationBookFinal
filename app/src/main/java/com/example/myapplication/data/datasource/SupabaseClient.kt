package com.example.myapplication.data.datasource

import android.content.Context
import com.example.myapplication.data.config.SupabaseConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

lateinit var supabase: SupabaseClient
    private set

private var isSupabaseInitialized = false

fun isSupabaseInitialized(): Boolean = isSupabaseInitialized

fun initializeSupabase(context: Context) {
    if (!isSupabaseInitialized) {
        supabase = createSupabaseClient(
            supabaseUrl = SupabaseConfig.SUPABASE_URL,
            supabaseKey = SupabaseConfig.SUPABASE_ANON_KEY
        ) {
            install(Postgrest)
            install(Auth) {
                autoLoadFromStorage = true
                alwaysAutoRefresh = true
                autoSaveToStorage = true
            }
            install(Storage)
        }
        
        isSupabaseInitialized = true
        
        // Log auth state after initialization
        android.util.Log.d("SupabaseClient", "Supabase initialized")
        try {
            val user = supabase.auth.currentUserOrNull()
            val session = supabase.auth.currentSessionOrNull()
            android.util.Log.d("SupabaseClient", "Initial auth state - User: ${user?.id}, Session: ${session != null}")
            if (session != null) {
                android.util.Log.d("SupabaseClient", "Access token exists, length: ${session.accessToken?.length ?: 0}")
                android.util.Log.d("SupabaseClient", "Token expires at: ${session.expiresAt}")
            }
        } catch (e: Exception) {
            android.util.Log.e("SupabaseClient", "Error checking auth state: ${e.message}")
        }
    }
}

