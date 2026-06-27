package com.jatmiko.todoapp.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.jatmiko.todoapp.repository.AuthRepository
import com.jatmiko.todoapp.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repo = AuthRepository()

    sealed class AuthState {
        data object Idle : AuthState()
        data object Loading : AuthState()
        data class Success(val user: FirebaseUser) : AuthState()
        data class Error(val message: String) : AuthState()
    }

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    val currentUser get() = repo.getCurrentUser()
    val isLoggedIn get() = repo.isLoggedIn()

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            _state.value = when (val result = repo.register(name, email, password)) {
                is Result.Success -> AuthState.Success(result.data)
                is Result.Error -> AuthState.Error(result.message)
                else -> AuthState.Error("Terjadi kesalahan")
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            _state.value = when (val result = repo.login(email, password)) {
                is Result.Success -> AuthState.Success(result.data)
                is Result.Error -> AuthState.Error(result.message)
                else -> AuthState.Error("Terjadi kesalahan")
            }
        }
    }

    fun logout() {
        repo.logout()
        _state.value = AuthState.Idle
    }

    fun resetState() {
        _state.value = AuthState.Idle
    }
}