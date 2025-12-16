package com.example.myapplication.data.repository

import com.example.myapplication.data.datasource.supabase
import io.github.jan.supabase.postgrest.from

class CategoryRepository {
    suspend fun getAllCategories(): Result<List<String>> {
        return try {
            val books = supabase.from("books").select().decodeList<com.example.myapplication.data.model.Book>()
            val categoriesFromBooks = books.mapNotNull { it.category }
                .filter { it.isNotBlank() }
                .distinct()
                .toSet()
            
            // Default categories yang harus selalu ada
            val defaultCategories = listOf("Biografi", "Komik", "Novel")
            
            // Gabungkan default categories dengan categories dari buku, lalu urutkan
            val allCategories = (defaultCategories + categoriesFromBooks).distinct().sorted()
            
            Result.success(allCategories)
        } catch (e: Throwable) {
            android.util.Log.e("CategoryRepository", "Get categories error: ${e.message}", e)
            Result.failure(Exception("Gagal mengambil kategori: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun addCategory(category: String): Result<Unit> {
        return try {
            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e("CategoryRepository", "Add category error: ${e.message}", e)
            Result.failure(Exception("Gagal menambahkan kategori: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun updateCategory(oldCategory: String, newCategory: String): Result<Unit> {
        return try {
            supabase.from("books")
                .update(mapOf("category" to newCategory)) {
                    filter {
                        eq("category", oldCategory)
                    }
                }
            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e("CategoryRepository", "Update category error: ${e.message}", e)
            Result.failure(Exception("Gagal mengupdate kategori: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun deleteCategory(category: String): Result<Unit> {
        return try {
            supabase.from("books")
                .update(mapOf("category" to "")) {
                    filter {
                        eq("category", category)
                    }
                }
            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e("CategoryRepository", "Delete category error: ${e.message}", e)
            Result.failure(Exception("Gagal menghapus kategori: ${e.message ?: "Unknown error"}"))
        }
    }
}

