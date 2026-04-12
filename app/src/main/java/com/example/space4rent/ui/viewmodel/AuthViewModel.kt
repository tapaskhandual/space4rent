package com.example.space4rent.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.space4rent.model.User
import com.example.space4rent.model.UserRole
import com.example.space4rent.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val user: User) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel : ViewModel() {
    var authUiState: AuthUiState by mutableStateOf(AuthUiState.Idle)
        private set

    var currentUser: User? by mutableStateOf(null)
        private set

    fun login(email: String, password: String) {
        viewModelScope.launch {
            authUiState = AuthUiState.Loading
            try {
                val user = RetrofitClient.instance.login(
                    mapOf("email" to email, "password" to password)
                )
                currentUser = user
                authUiState = AuthUiState.Success(user)
            } catch (e: Exception) {
                authUiState = AuthUiState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun register(name: String, email: String, password: String, role: UserRole) {
        viewModelScope.launch {
            authUiState = AuthUiState.Loading
            try {
                val user = RetrofitClient.instance.register(
                    mapOf(
                        "id" to UUID.randomUUID().toString(),
                        "name" to name,
                        "email" to email,
                        "password" to password,
                        "role" to role.name
                    )
                )
                currentUser = user
                authUiState = AuthUiState.Success(user)
            } catch (e: Exception) {
                authUiState = AuthUiState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun logout() {
        currentUser = null
        authUiState = AuthUiState.Idle
    }
}
