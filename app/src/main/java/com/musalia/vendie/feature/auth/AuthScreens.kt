package com.musalia.vendie.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun AuthGateScreen(
    uiState: AuthUiState,
    onSelectMode: (AuthMode) -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (fullName: String, email: String, phone: String?, password: String) -> Unit,
    onResetPassword: (email: String, phone: String?, newPassword: String) -> Unit
) {
    when (uiState.mode) {
        AuthMode.WELCOME -> WelcomeScreen(uiState.infoMessage, { onSelectMode(AuthMode.SIGN_UP) }, { onSelectMode(AuthMode.LOGIN) })
        AuthMode.LOGIN -> LoginScreen(uiState, onLogin, { onSelectMode(AuthMode.SIGN_UP) }, { onSelectMode(AuthMode.RECOVER) })
        AuthMode.SIGN_UP -> SignUpScreen(uiState, onRegister, { onSelectMode(AuthMode.LOGIN) })
        AuthMode.RECOVER -> RecoverPasswordScreen(uiState, onResetPassword, { onSelectMode(AuthMode.LOGIN) })
    }
}

@Composable
private fun WelcomeScreen(infoMessage: String?, onCreateAccount: () -> Unit, onSignIn: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Vendie", style = MaterialTheme.typography.displaySmall)
        Text("Run better. Grow smarter. Connect further.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Offline-first operating companion for small, informal, and independent businesses. Zero subscriptions required.", style = MaterialTheme.typography.bodyMedium)
        infoMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        Button(onClick = onCreateAccount, modifier = Modifier.fillMaxWidth()) { Text("Create Account") }
        OutlinedButton(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) { Text("Sign In") }
    }
}

@Composable
private fun LoginScreen(uiState: AuthUiState, onLogin: (String, String) -> Unit, onGoSignUp: () -> Unit, onGoRecover: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Sign In", style = MaterialTheme.typography.headlineMedium)
        uiState.infoMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Button(onClick = { onLogin(email, password) }, enabled = !uiState.isBusy, modifier = Modifier.fillMaxWidth()) { Text(if (uiState.isBusy) "Signing in..." else "Sign In") }
        TextButton(onClick = onGoRecover) { Text("Forgot password?") }
        TextButton(onClick = onGoSignUp) { Text("Need an account? Sign up") }
    }
}

@Composable
private fun SignUpScreen(uiState: AuthUiState, onRegister: (String, String, String?, String) -> Unit, onGoLogin: () -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Create Account", style = MaterialTheme.typography.headlineMedium)
        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedTextField(fullName, { fullName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { phone = it }, label = { Text("Phone (optional)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Password (6+ chars)") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Button(onClick = { onRegister(fullName, email, phone.ifBlank { null }, password) }, enabled = !uiState.isBusy, modifier = Modifier.fillMaxWidth()) { Text(if (uiState.isBusy) "Creating..." else "Create Account") }
        TextButton(onClick = onGoLogin) { Text("Already have an account? Sign in") }
    }
}

@Composable
private fun RecoverPasswordScreen(uiState: AuthUiState, onResetPassword: (String, String?, String) -> Unit, onBackToLogin: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Reset Local Password", style = MaterialTheme.typography.headlineMedium)
        Text("Offline recovery verifies your saved account details and rotates the local salted hash.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedTextField(email, { email = it }, label = { Text("Account Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { phone = it }, label = { Text("Saved Phone (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(newPassword, { newPassword = it }, label = { Text("New Password (6+ chars)") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Button(onClick = { onResetPassword(email, phone.ifBlank { null }, newPassword) }, enabled = !uiState.isBusy, modifier = Modifier.fillMaxWidth()) { Text("Update Password") }
        TextButton(onClick = onBackToLogin) { Text("Back to Sign In") }
    }
}