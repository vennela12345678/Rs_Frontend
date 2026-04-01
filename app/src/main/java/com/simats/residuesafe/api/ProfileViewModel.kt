package com.simats.residuesafe.api

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

sealed class ProfileState {
    object Idle : ProfileState()
    object Loading : ProfileState()
    data class Success(val message: String) : ProfileState()
    data class Error(val message: String) : ProfileState()
}

class ProfileViewModel : ViewModel() {
    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Idle)
    val profileState: StateFlow<ProfileState> = _profileState

    private val apiService by lazy { RetrofitClient.instance }

    fun updateProfile(request: UpdateProfileRequest) {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            try {
                val response = apiService.updateProfile(request)
                handleResponse(response, "Profile update failed")
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    fun deleteAccount(request: DeleteAccountRequest) {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            try {
                val response = apiService.deleteAccount(request)
                handleResponse(response, "Account deletion failed")
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    fun changePassword(request: ChangePasswordRequest) {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            try {
                val response = apiService.changePassword(request)
                handleResponse(response, "Password change failed")
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    fun resetState() {
        _profileState.value = ProfileState.Idle
    }

    private fun handleResponse(response: retrofit2.Response<BaseResponse>, defaultError: String) {
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.status == "success") {
                _profileState.value = ProfileState.Success(body.message)
            } else {
                _profileState.value = ProfileState.Error(body?.message ?: defaultError)
            }
        } else {
            val errorBody = response.errorBody()?.string()
            val message = try {
                JSONObject(errorBody ?: "{}").getString("message")
            } catch (e: Exception) {
                defaultError
            }
            _profileState.value = ProfileState.Error(message)
        }
    }
}
