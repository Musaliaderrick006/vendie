package com.musalia.vendie.feature.auth

import com.musalia.vendie.core.ui.LanguageSwitch
import com.musalia.vendie.core.common.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.musalia.vendie.core.ui.VendiePalette

@Composable
fun AuthGateScreen(
    uiState: AuthUiState,
    onSelectMode: (AuthMode) -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (fullName: String, email: String, phone: String?, password: String) -> Unit,
    onResetPassword: (email: String, phone: String?, newPassword: String) -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (uiState.mode) {
            AuthMode.WELCOME -> WelcomeScreen(uiState.infoMessage, { onSelectMode(AuthMode.SIGN_UP) }, { onSelectMode(AuthMode.LOGIN) })
            AuthMode.LOGIN -> LoginScreen(uiState, onLogin, { onSelectMode(AuthMode.SIGN_UP) }, { onSelectMode(AuthMode.RECOVER) })
            AuthMode.SIGN_UP -> SignUpScreen(uiState, onRegister, { onSelectMode(AuthMode.LOGIN) })
            AuthMode.RECOVER -> RecoverPasswordScreen(uiState, onResetPassword, { onSelectMode(AuthMode.LOGIN) })
        }
    }
}

@Composable
private fun WelcomeScreen(infoMessage: String?, onCreateAccount: () -> Unit, onSignIn: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(VendiePalette.HeroStart, VendiePalette.HeroEnd)))
                .padding(28.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr("OFFLINE-FIRST BUSINESS OS"), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.78f))
                Text("Vendie", style = MaterialTheme.typography.displaySmall, color = Color.White)
                Text(
                    tr("Run better. Grow smarter. Connect further."),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(tr("Built for independent businesses"), style = MaterialTheme.typography.titleMedium)
                Text(
                    tr("Track stock, daily sales, expenses, customer credit, and live cashflow — completely offline with zero subscriptions."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                infoMessage?.let { BannerMessage(it, isError = false) }
                Button(
                    onClick = onCreateAccount,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VendiePalette.EmeraldPrimary)
                ) { Text(tr("Create Account")) }
                OutlinedButton(
                    onClick = onSignIn,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text(tr("Sign In")) }
                LanguageSwitch()
            }
        }
    }
}

@Composable
private fun LoginScreen(uiState: AuthUiState, onLogin: (String, String) -> Unit, onGoSignUp: () -> Unit, onGoRecover: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    AuthFormScaffold(title = tr("Welcome back"), subtitle = tr("Sign in to access your local businesses.")) {
        uiState.infoMessage?.let { BannerMessage(it, isError = false) }
        uiState.errorMessage?.let { BannerMessage(it, isError = true) }
        OutlinedTextField(email, { email = it }, label = { Text(tr("Email")) }, singleLine = true, shape = RoundedCornerShape(12.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text(tr("Password")) }, singleLine = true, shape = RoundedCornerShape(12.dp), visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { onLogin(email, password) },
            enabled = !uiState.isBusy,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text(if (uiState.isBusy) tr("Signing in...") else tr("Sign In")) }
        TextButton(onClick = onGoRecover) { Text(tr("Forgot password?")) }
        TextButton(onClick = onGoSignUp) { Text(tr("Need an account? Create one")) }
    }
}

@Composable
private fun SignUpScreen(uiState: AuthUiState, onRegister: (String, String, String?, String) -> Unit, onGoLogin: () -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    AuthFormScaffold(title = tr("Create account"), subtitle = tr("Your data stays on this device.")) {
        uiState.errorMessage?.let { BannerMessage(it, isError = true) }
        OutlinedTextField(fullName, { fullName = it }, label = { Text(tr("Full Name")) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text(tr("Email")) }, singleLine = true, shape = RoundedCornerShape(12.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { phone = it }, label = { Text(tr("Phone (needed to reset a password)")) }, singleLine = true, shape = RoundedCornerShape(12.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text(tr("Password (6+ chars)")) }, singleLine = true, shape = RoundedCornerShape(12.dp), visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { onRegister(fullName, email, phone.ifBlank { null }, password) },
            enabled = !uiState.isBusy,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text(if (uiState.isBusy) tr("Creating...") else tr("Create Account")) }
        TextButton(onClick = onGoLogin) { Text(tr("Already have an account? Sign in")) }
    }
}

@Composable
private fun RecoverPasswordScreen(uiState: AuthUiState, onResetPassword: (String, String?, String) -> Unit, onBackToLogin: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    AuthFormScaffold(title = tr("Reset password"), subtitle = tr("Enter the email and phone number saved on this account.")) {
        uiState.errorMessage?.let { BannerMessage(it, isError = true) }
        OutlinedTextField(email, { email = it }, label = { Text(tr("Account Email")) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { phone = it }, label = { Text(tr("Saved Phone")) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(newPassword, { newPassword = it }, label = { Text(tr("New Password (6+ chars)")) }, singleLine = true, shape = RoundedCornerShape(12.dp), visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { onResetPassword(email, phone.ifBlank { null }, newPassword) },
            enabled = !uiState.isBusy,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text(tr("Update Password")) }
        TextButton(onClick = onBackToLogin) { Text(tr("Back to Sign In")) }
    }
}

@Composable
private fun AuthFormScaffold(title: String, subtitle: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("VENDIE", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = VendiePalette.EmeraldPrimary)
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun BannerMessage(text: String, isError: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isError) VendiePalette.DangerSoft else VendiePalette.EmeraldSoft,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = tr(text),
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) VendiePalette.Danger else VendiePalette.EmeraldDark
        )
    }
}
