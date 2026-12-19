package com.example.postbrowser

import android.app.Application
import androidx.room.Room
import com.example.postbrowser.data.local.AppDatabase
import com.example.postbrowser.data.remote.PostApi
import com.example.postbrowser.data.repository.DefaultPostRepository
import com.example.postbrowser.data.repository.PostRepository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PostApp : Application() {
    val authRepository: com.example.postbrowser.data.auth.AuthRepository =
        com.example.postbrowser.data.auth.DefaultAuthRepository()
    // DI manual sederhana
    lateinit var repository: PostRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = Room.databaseBuilder(this, AppDatabase::class.java, "posts.db").build()
        val api = Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PostApi::class.java)
        repository = DefaultPostRepository(api, db.postDao())
    }
}
