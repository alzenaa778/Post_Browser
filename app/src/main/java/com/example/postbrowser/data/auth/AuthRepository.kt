package com.example.postbrowser.data.auth

import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val authState: StateFlow<AuthState>

    suspend fun signIn(userName: String)
    fun signOut()

    /** Dipanggil saat sesi expired/401. true = sesi berhasil dipulihkan. */
    fun handleUnauthorized(): Boolean
}