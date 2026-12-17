package com.example.postbrowser.data.auth

import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** FakeAuthProvider: sesi hanya disimpan di memori. */
class DefaultAuthRepository : AuthRepository {

    private val _authState = MutableStateFlow<AuthState>(AuthState.SignedOut)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private var session: Session? = null
    private var hasRefreshed = false

    override suspend fun signIn(userName: String) {
        _authState.value = AuthState.Loading
        delay(800) // simulasi jaringan

        if (userName.isBlank()) {
            _authState.value = AuthState.Error("Nama tidak boleh kosong")
            return
        }
        session = newSession(userName.trim())
        hasRefreshed = false
        _authState.value = AuthState.SignedIn(userName.trim())
    }

    override fun signOut() {
        session = null
        _authState.value = AuthState.SignedOut
    }

    // Refresh hanya sekali per login, supaya tidak looping
    override fun handleUnauthorized(): Boolean {
        val current = session
        if (current == null || hasRefreshed) {
            signOut()
            return false
        }
        hasRefreshed = true
        session = newSession(current.userName)
        return true
    }

    private fun newSession(userName: String) = Session(
        userName = userName,
        accessToken = UUID.randomUUID().toString(), // token palsu, tidak ditulis di kode
        expiresAtMillis = System.currentTimeMillis() + 5 * 60_000
    )
}