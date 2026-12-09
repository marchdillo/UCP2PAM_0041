package com.example.ucp2ternakku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2ternakku.data.TokenManager
import com.example.ucp2ternakku.model.LoginRequest
import com.example.ucp2ternakku.model.RegisterRequest
import com.example.ucp2ternakku.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application.applicationContext)
    private val repository = TernakRepository(application.applicationContext)

    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn: StateFlow<Boolean?> = _isLoggedIn.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _username = MutableStateFlow<String?>(null)
    val username: StateFlow<String?> = _username.asStateFlow()

    init {
        observeUsername()
        checkSession()
    }

    private fun observeUsername() {
        viewModelScope.launch {
            tokenManager.username.collect { _username.value = it }
        }
    }

    fun checkSession() {
        viewModelScope.launch {
            val token = tokenManager.token.first()
            _isLoggedIn.value = !token.isNullOrBlank()
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Email dan password wajib diisi"
            return
        }
        _isLoading.value = true
        _errorMessage.value = null
        _successMessage.value = null
        viewModelScope.launch {
            val result = repository.login(LoginRequest(email, password))
            result.onSuccess { response ->
                val token = response.token
                val username = response.user?.username
                if (!token.isNullOrBlank() && !username.isNullOrBlank()) {
                    tokenManager.saveSession(token, username)
                    _isLoggedIn.value = true
                    _successMessage.value = response.message
                } else {
                    _errorMessage.value = "Token atau data user tidak valid"
                }
            }.onFailure { error ->
                _errorMessage.value = error.message
            }
            _isLoading.value = false
        }
    }

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        when {
            username.isBlank() -> {
                _errorMessage.value = "Username wajib diisi"
                return
            }
            email.isBlank() -> {
                _errorMessage.value = "Email wajib diisi"
                return
            }
            password.isBlank() -> {
                _errorMessage.value = "Password wajib diisi"
                return
            }
            password.length < 6 -> {
                _errorMessage.value = "Password minimal 6 karakter"
                return
            }
            password != confirmPassword -> {
                _errorMessage.value = "Password dan konfirmasi password tidak cocok"
                return
            }
        }
        _isLoading.value = true
        _errorMessage.value = null
        _successMessage.value = null
        viewModelScope.launch {
            val result = repository.register(RegisterRequest(username, email, password))
            result.onSuccess { response ->
                _successMessage.value = response.message
            }.onFailure { error ->
                _errorMessage.value = error.message
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearToken()
            _isLoggedIn.value = false
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
