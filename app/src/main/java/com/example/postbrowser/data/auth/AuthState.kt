package com.example.postbrowser.data.auth

sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val userName: String) : AuthState
    data class Error(val message: String) : AuthState
}