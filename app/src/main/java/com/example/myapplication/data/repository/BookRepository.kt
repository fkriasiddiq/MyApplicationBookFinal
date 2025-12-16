package com.example.myapplication.data.repository

import com.example.myapplication.data.config.SupabaseConfig
import com.example.myapplication.data.datasource.supabase
import com.example.myapplication.data.model.Book
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import java.io.File

class BookRepository {
    suspend fun uploadCoverImage(file: File): Result<String> {
        return try {
            val fileName = "cover_${System.currentTimeMillis()}_${file.name}"
            val fileBytes = file.readBytes()
            supabase.storage.from("book").upload(fileName, fileBytes, upsert = true)
            val publicUrl = "${SupabaseConfig.SUPABASE_URL}/storage/v1/object/public/book/$fileName"
            Result.success(publicUrl)
        } catch (e: Throwable) {
            android.util.Log.e("BookRepository", "Upload cover error: ${e.message}", e)
            Result.failure(Exception("Gagal mengupload cover: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun addBook(
        title: String,
        author: String,
        category: String,
        bookCode: String,
        series: String,
        language: String,
        publisher: String,
        cityOfPublication: String,
        yearOfPublication: String,
        entryDate: String,
        description: String,
        coverUrl: String?
    ): Result<Unit> {
        return try {
            val book = Book(
                title = title,
                author = author,
                category = category,
                bookCode = bookCode,
                series = series,
                language = language,
                publisher = publisher,
                cityOfPublication = cityOfPublication,
                yearOfPublication = yearOfPublication,
                entryDate = entryDate,
                description = description,
                coverUrl = coverUrl
            )

            supabase.from("books").insert(book)
            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e("BookRepository", "Add book error: ${e.message}", e)
            Result.failure(Exception("Gagal menambahkan buku: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun getAllBooks(): Result<List<Book>> {
        return try {
            val books = supabase.from("books").select().decodeList<Book>()
            Result.success(books)
        } catch (e: Throwable) {
            android.util.Log.e("BookRepository", "Get books error: ${e.message}", e)
            Result.failure(Exception("Gagal mengambil data buku: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun deleteBook(bookId: Int): Result<Unit> {
        return try {
            supabase.from("books").delete {
                filter {
                    eq("id", bookId)
                }
            }
            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e("BookRepository", "Delete book error: ${e.message}", e)
            Result.failure(Exception("Gagal menghapus buku: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun getBookById(bookId: Int): Result<Book> {
        return try {
            val books = supabase.from("books")
                .select {
                    filter {
                        eq("id", bookId)
                    }
                }
                .decodeList<Book>()
            
            if (books.isEmpty()) {
                Result.failure(Exception("Buku tidak ditemukan"))
            } else {
                Result.success(books.first())
            }
        } catch (e: Throwable) {
            android.util.Log.e("BookRepository", "Get book by id error: ${e.message}", e)
            Result.failure(Exception("Gagal mengambil buku: ${e.message ?: "Unknown error"}"))
        }
    }

    suspend fun updateBook(
        bookId: Int,
        title: String,
        author: String,
        category: String,
        bookCode: String,
        series: String,
        language: String,
        publisher: String,
        cityOfPublication: String,
        yearOfPublication: String,
        entryDate: String,
        description: String,
        coverUrl: String?
    ): Result<Unit> {
        return try {
            val book = Book(
                id = bookId,
                title = title,
                author = author,
                category = category,
                bookCode = bookCode,
                series = series,
                language = language,
                publisher = publisher,
                cityOfPublication = cityOfPublication,
                yearOfPublication = yearOfPublication,
                entryDate = entryDate,
                description = description,
                coverUrl = coverUrl
            )

            supabase.from("books").update(book) {
                filter {
                    eq("id", bookId)
                }
            }
            Result.success(Unit)
        } catch (e: Throwable) {
            android.util.Log.e("BookRepository", "Update book error: ${e.message}", e)
            Result.failure(Exception("Gagal mengupdate buku: ${e.message ?: "Unknown error"}"))
        }
    }
}

