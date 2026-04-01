package com.simats.residuesafe.api

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.residuesafe.FarmData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AdminDashboardState {
    object Idle : AdminDashboardState()
    object Loading : AdminDashboardState()
    data class Success(val stats: AdminStats, val recentFarms: List<FarmData>) : AdminDashboardState()
    data class Error(val message: String) : AdminDashboardState()
}

sealed class AdminFarmsState {
    object Idle : AdminFarmsState()
    object Loading : AdminFarmsState()
    data class Success(val count: Int, val farms: List<FarmData>) : AdminFarmsState()
    data class Error(val message: String) : AdminFarmsState()
}

sealed class AdminDrugsState {
    object Idle : AdminDrugsState()
    object Loading : AdminDrugsState()
    data class Success(val drugs: List<com.simats.residuesafe.DrugData>) : AdminDrugsState()
    data class Error(val message: String) : AdminDrugsState()
}

class AdminViewModel : ViewModel() {
    private val _dashboardState = MutableStateFlow<AdminDashboardState>(AdminDashboardState.Idle)
    val dashboardState: StateFlow<AdminDashboardState> = _dashboardState

    private val _farmsState = MutableStateFlow<AdminFarmsState>(AdminFarmsState.Idle)
    val farmsState: StateFlow<AdminFarmsState> = _farmsState

    private val _drugsState = MutableStateFlow<AdminDrugsState>(AdminDrugsState.Idle)
    val drugsState: StateFlow<AdminDrugsState> = _drugsState

    private val apiService by lazy { RetrofitClient.instance }

    fun fetchDashboardData() {
        viewModelScope.launch {
            _dashboardState.value = AdminDashboardState.Loading
            try {
                val response = apiService.getAdminDashboard()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.status == "success" && body.stats != null) {
                        _dashboardState.value = AdminDashboardState.Success(
                            body.stats, 
                            body.recentFarms ?: emptyList()
                        )
                    } else {
                        _dashboardState.value = AdminDashboardState.Error(body?.message ?: "Data retrieval failed")
                    }
                } else {
                    _dashboardState.value = AdminDashboardState.Error("Server error: ${response.code()}")
                }
            } catch (e: Exception) {
                _dashboardState.value = AdminDashboardState.Error("Network error: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun fetchAllFarms(search: String? = null) {
        viewModelScope.launch {
            _farmsState.value = AdminFarmsState.Loading
            try {
                val response = apiService.getAllFarms(search)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.status == "success") {
                        _farmsState.value = AdminFarmsState.Success(
                            body.count ?: 0, 
                            body.data ?: emptyList()
                        )
                    } else {
                        _farmsState.value = AdminFarmsState.Error("Error: ${body?.status}")
                    }
                } else {
                    _farmsState.value = AdminFarmsState.Error("Server error: ${response.code()}")
                }
            } catch (e: Exception) {
                _farmsState.value = AdminFarmsState.Error("Network error: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun fetchAllDrugs() {
        viewModelScope.launch {
            _drugsState.value = AdminDrugsState.Loading
            try {
                val response = apiService.getAllDrugs()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.status == "success") {
                        _drugsState.value = AdminDrugsState.Success(body.data ?: emptyList())
                    } else {
                        _drugsState.value = AdminDrugsState.Error("Error: ${body?.status}")
                    }
                } else {
                    _drugsState.value = AdminDrugsState.Error("Server error: ${response.code()}")
                }
            } catch (e: Exception) {
                _drugsState.value = AdminDrugsState.Error("Network error: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun addDrug(request: AddDrugRequest, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = apiService.addDrug(request)
                if (response.isSuccessful) {
                    onSuccess()
                    fetchAllDrugs() // Refresh the list
                } else {
                    onError("Failed to add drug: ${response.code()}")
                }
            } catch (e: Exception) {
                onError("Network error: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun editDrug(request: EditDrugRequest, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = apiService.editDrug(request)
                if (response.isSuccessful) {
                    onSuccess()
                    fetchAllDrugs() // Refresh the list
                } else {
                    onError("Failed to update drug: ${response.code()}")
                }
            } catch (e: Exception) {
                onError("Network error: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }
    fun updateAdminProfile(request: AdminUpdateProfileRequest, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = apiService.updateAdminProfile(request)
                if (response.isSuccessful) {
                    onSuccess()
                } else {
                    onError("Failed to update profile: ${response.code()}")
                }
            } catch (e: Exception) {
                onError("Network error: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun changePassword(request: ChangePasswordRequest, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = apiService.adminChangePassword(request)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.status == "success") {
                        onSuccess()
                    } else {
                        onError(body?.message ?: "Failed to change password")
                    }
                } else {
                    onError("Server error: ${response.code()}")
                }
            } catch (e: Exception) {
                onError("Network error: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }
}
