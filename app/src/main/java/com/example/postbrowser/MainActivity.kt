package com.example.postbrowser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.postbrowser.navigation.AppRoot
import com.example.postbrowser.ui.PostViewModel
import com.example.postbrowser.ui.auth.AuthViewModel

class MainActivity : ComponentActivity() {

    private val factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val app = application as PostApp
            return if (modelClass == AuthViewModel::class.java) {
                AuthViewModel(app.authRepository) as T
            } else {
                PostViewModel(app.repository) as T
            }
        }
    }

    private val authViewModel: AuthViewModel by viewModels { factory }
    private val postViewModel: PostViewModel by viewModels { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme { Surface { AppRoot(authViewModel, postViewModel) } }
        }
    }
}