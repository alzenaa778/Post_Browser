package com.example.postbrowser.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.postbrowser.data.auth.AuthState

@Composable
fun AuthScreen(state: AuthState, onSignIn: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") } // tetap ada saat rotasi

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Masuk", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nama") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (state is AuthState.Error) {
            Text(state.message, color = MaterialTheme.colorScheme.error)
        }

        if (state is AuthState.Loading) {
            CircularProgressIndicator()
        } else {
            Button(onClick = { onSignIn(name) }, modifier = Modifier.fillMaxWidth()) {
                Text("Sign in")
            }
        }
    }
}