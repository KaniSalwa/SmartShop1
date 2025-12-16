package com.example.smartshop1.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class AuthState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun signIn(email: String, password: String) {
        // Validation basique
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState(
                errorMessage = "Email et mot de passe requis"
            )
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState(isLoading = true)

            try {
                auth.signInWithEmailAndPassword(email, password).await()
                _authState.value = AuthState(isSuccess = true)
            } catch (e: Exception) {
                _authState.value = AuthState(
                    errorMessage = e.message ?: "Erreur de connexion"
                )
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState()
    }
}