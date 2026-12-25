package com.musalia.vendie.viewmodels

import android.content.Context
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.musalia.vendie.navigation.ROUT_LOGIN
import com.musalia.vendie.navigation.ROUT_VENDOR_HOME_SCREEN

class AuthViewModel(
    private val navController: NavController,
    private val context: Context
) {

    private val mAuth: FirebaseAuth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser?
        get() = mAuth.currentUser

    fun getDisplayName(): String {
        return currentUser?.displayName ?: "User"
    }

    // Sign Up
    fun signup(
        email: String,
        password: String,
        confirmPassword: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            onResult(false, "Email and password cannot be blank")
            return
        }

        if (password != confirmPassword) {
            onResult(false, "Passwords do not match")
            return
        }

        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, null)
                    navController.navigate(ROUT_VENDOR_HOME_SCREEN) {
                        popUpTo(0)
                    }
                } else {
                    onResult(false, task.exception?.message ?: "Sign up failed")
                }
            }
    }

    // Login
    fun login(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (email.isBlank() || password.isBlank()) {
            onResult(false, "Email and password cannot be blank")
            return
        }

        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, null)
                    navController.navigate(ROUT_VENDOR_HOME_SCREEN) {
                        popUpTo(0)
                    }
                } else {
                    onResult(false, task.exception?.message ?: "Login failed")
                }
            }
    }

    // Logout
    fun logout() {
        mAuth.signOut()
        navController.navigate(ROUT_LOGIN) {
            popUpTo(0)
        }
    }

    // Check login status
    fun isLoggedIn(): Boolean = currentUser != null
}
