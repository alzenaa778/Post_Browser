package com.example.postbrowser.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.postbrowser.data.auth.AuthState
import com.example.postbrowser.ui.PostRoute
import com.example.postbrowser.ui.PostViewModel
import com.example.postbrowser.ui.auth.AuthScreen
import com.example.postbrowser.ui.auth.AuthViewModel

@Composable
fun AppRoot(auth: AuthViewModel, posts: PostViewModel) {
    val state by auth.authState.collectAsStateWithLifecycle()
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }

    // Auth gate: MainGraph hanya dibuat saat SignedIn
    if (state is AuthState.SignedIn) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                val id = selectedId
                if (id == null) {
                    PostRoute(posts, onOpen = { selectedId = it })
                } else {
                    BackHandler { selectedId = null }
                    DetailScreen(posts, id, onBack = { selectedId = null })
                }
            }
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                OutlinedButton(onClick = auth::simulateUnauthorized) { Text("Simulasi 401") }
                Button(onClick = { selectedId = null; auth.signOut() }) { Text("Logout") }
            }
        }
    } else {
        Box(Modifier.fillMaxSize()) {
            AuthScreen(state, auth::signIn)
            TextButton(
                onClick = { selectedId = 1 }, // simulasi deep link
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
            ) { Text("Simulasi deep link ke detail #1") }
        }
    }
}

@Composable
private fun DetailScreen(posts: PostViewModel, id: Int, onBack: () -> Unit) {
    val state by posts.uiState.collectAsStateWithLifecycle()
    val post = state.posts.firstOrNull { it.id == id }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("Kembali") }
        Text(post?.title ?: "Data belum tersedia", style = MaterialTheme.typography.titleLarge)
        Text(post?.body ?: "")
    }
}