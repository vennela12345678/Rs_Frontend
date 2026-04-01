package com.simats.residuesafe.api

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val message: String, val user: User? = null) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val apiService by lazy { RetrofitClient.instance }

    // Updated to support both Farmer and Admin login
    fun login(request: LoginRequest, isAdmin: Boolean = false) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                if (isAdmin) {
                    val response = apiService.adminLogin(request)
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body?.status == "success") {
                            // Map AdminData to standard User model for app-wide compatibility
                            val user = body.data?.let { User(it.adminId, "Administrator", it.email, "") }
                            _authState.value = AuthState.Success(body.message, user)
                        } else {
                            _authState.value = AuthState.Error(body?.message ?: "Admin login failed")
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        _authState.value = AuthState.Error(parseErrorMessage(errorBody))
                    }
                } else {
                    val response = apiService.login(request)
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body?.status == "success") {
                            _authState.value = AuthState.Success(body.message, body.user)
                        } else {
                            _authState.value = AuthState.Error(body?.message ?: "Login failed")
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        _authState.value = AuthState.Error(parseErrorMessage(errorBody))
                    }
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    fun register(request: RegisterRequest) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = apiService.register(request)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.status == "success") {
                        _authState.value = AuthState.Success(body.message)
                    } else {
                        _authState.value = AuthState.Error(body?.message ?: "Registration failed")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    _authState.value = AuthState.Error(parseErrorMessage(errorBody))
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = apiService.forgotPassword(ForgotPasswordRequest(email))
                handleSimpleResponse(response, "Failed to send OTP")
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    fun verifyOtp(email: String, otp: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = apiService.verifyOtp(VerifyOtpRequest(email, otp))
                handleSimpleResponse(response, "Invalid OTP")
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    fun resetPassword(request: ResetPasswordRequest) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = apiService.resetPassword(request)
                handleSimpleResponse(response, "Password reset failed")
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    private fun handleSimpleResponse(response: retrofit2.Response<RegisterResponse>, defaultError: String) {
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.status == "success") {
                _authState.value = AuthState.Success(body.message)
            } else {
                _authState.value = AuthState.Error(body?.message ?: defaultError)
            }
        } else {
            val errorBody = response.errorBody()?.string()
            _authState.value = AuthState.Error(parseErrorMessage(errorBody))
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }

    private fun parseErrorMessage(errorBody: String?): String {
        return try {
            JSONObject(errorBody ?: "{}").getString("message")
        } catch (e: Exception) {
            "An unexpected error occurred"
        }
    }
}
