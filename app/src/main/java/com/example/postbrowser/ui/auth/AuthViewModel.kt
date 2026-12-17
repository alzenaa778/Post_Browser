package com.example.postbrowser.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postbrowser.data.auth.AuthRepository
import com.example.postbrowser.data.auth.AuthState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    // Read-only: UI hanya bisa membaca, tidak bisa mengubah
    val authState: StateFlow<AuthState> = repository.authState

    fun signIn(userName: String) {
        if (authState.value is AuthState.Loading) return // cegah klik ganda
        viewModelScope.launch { repository.signIn(userName) }
    }

    fun signOut() = repository.signOut()

    fun simulateUnauthorized() {
        repository.handleUnauthorized()
    }
}