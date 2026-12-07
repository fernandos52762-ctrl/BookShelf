package com.example.bookshelf

import android.content.Context
import com.example.bookshelf.data.BookApiService
import com.example.bookshelf.data.BookDatabase
import com.example.bookshelf.data.BookRepository
import com.example.bookshelf.data.BookRepositoryImpl
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit



class AppContainer (context: Context){


    private val configuredJson = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }


    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor {  chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "BookShelf/1.0 (CMP431 Fernando's project)")
                .build()
            chain.proceed(request)



        }
        .build()


    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://openlibrary.org/")
        .client(okHttpClient)
        .addConverterFactory(configuredJson.asConverterFactory("application/json".toMediaType()))
        .build()


    private val apiService: BookApiService by lazy {
        retrofit.create(BookApiService::class.java)
    }

    private val database: BookDatabase = BookDatabase.getDatabase(context)

    val repository: BookRepository by lazy {
        BookRepositoryImpl(database.bookDao(), apiService)
    }
}


