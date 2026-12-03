package com.androidassistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.androidassistant.ui.components.GlassCard
import com.androidassistant.ui.theme.Background
import com.androidassistant.ui.theme.Muted
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val auth = remember { if (FirebaseApp.getApps(context).isNotEmpty()) FirebaseAuth.getInstance() else null }
    var user by remember { mutableStateOf(auth?.currentUser) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser }
        auth?.addAuthStateListener(listener)
        onDispose { auth?.removeAuthStateListener(listener) }
    }
    Column(Modifier.fillMaxSize().background(Background).safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
        if (auth == null) {
            GlassCard(Modifier.fillMaxWidth()) { Text("Firebase is not configured."); Text("Add your Firebase project file to enable account sign-in.", color = Muted, style = MaterialTheme.typography.bodySmall) }
        } else if (user != null) {
            GlassCard(Modifier.fillMaxWidth()) { Text("Signed in", style = MaterialTheme.typography.titleMedium); Text(user?.email.orEmpty(), color = Muted) }
            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = { auth.signOut(); password = "" }, modifier = Modifier.fillMaxWidth()) { Text("Sign out") }
        } else {
            Text("Sign in or create an account", style = MaterialTheme.typography.titleMedium)
            Text("Requires internet and a configured Firebase project.", color = Muted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") }, enabled = !busy, singleLine = true, shape = RoundedCornerShape(20.dp))
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Password") }, enabled = !busy, singleLine = true, visualTransformation = PasswordVisualTransformation(), shape = RoundedCornerShape(20.dp))
            Spacer(Modifier.height(16.dp))
            fun authenticate(signUp: Boolean) {
                if (email.isBlank() || password.isBlank()) { error = "Enter your email and password."; return }
                busy = true; error = ""
                val task = if (signUp) auth.createUserWithEmailAndPassword(email.trim(), password) else auth.signInWithEmailAndPassword(email.trim(), password)
                task.addOnCompleteListener { result ->
                    busy = false
                    password = ""
                    if (!result.isSuccessful) error = "Could not sign in. Check your account details, connection and Firebase setup."
                }
            }
            Button(onClick = { authenticate(false) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Please wait…" else "Sign in") }
            OutlinedButton(onClick = { authenticate(true) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Create account") }
            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}
