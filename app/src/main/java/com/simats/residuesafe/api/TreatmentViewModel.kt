package com.simats.residuesafe.api

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

sealed class TreatmentState {
    object Idle : TreatmentState()
    object Loading : TreatmentState()
    data class Success(val message: String, val summary: WithdrawalSummary? = null) : TreatmentState()
    data class Error(val message: String) : TreatmentState()
}

sealed class WithdrawalState {
    object Idle : WithdrawalState()
    object Loading : WithdrawalState()
    data class Success(val response: WithdrawalStatusResponse) : WithdrawalState()
    data class Error(val message: String) : WithdrawalState()
}

sealed class HistoryState {
    object Idle : HistoryState()
    object Loading : HistoryState()
    data class Success(val history: List<HistoryRecord>) : HistoryState()
    data class Error(val message: String) : HistoryState()
}

class TreatmentViewModel : ViewModel() {
    private val _treatmentState = MutableStateFlow<TreatmentState>(TreatmentState.Idle)
    val treatmentState: StateFlow<TreatmentState> = _treatmentState

    private val _withdrawalState = MutableStateFlow<WithdrawalState>(WithdrawalState.Idle)
    val withdrawalState: StateFlow<WithdrawalState> = _withdrawalState

    private val _historyState = MutableStateFlow<HistoryState>(HistoryState.Idle)
    val historyState: StateFlow<HistoryState> = _historyState

    fun addTreatment(request: AddTreatmentRequest) {
        viewModelScope.launch {
            _treatmentState.value = TreatmentState.Loading
            try {
                val response = RetrofitClient.instance.addTreatment(request)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.status == "success") {
                        _treatmentState.value = TreatmentState.Success(body.message, body.withdrawal_summary)
                    } else {
                        _treatmentState.value = TreatmentState.Error(body.message)
                    }
                } else {
                    val errorMsg = response.errorBody()?.string()?.let {
                        try { JSONObject(it).getString("message") } catch (e: Exception) { "Failed to record treatment" }
                    } ?: "Failed to record treatment"
                    _treatmentState.value = TreatmentState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _treatmentState.value = TreatmentState.Error(e.message ?: "Network error occurred")
            }
        }
    }

    fun getWithdrawalStatus(userId: Int) {
        viewModelScope.launch {
            _withdrawalState.value = WithdrawalState.Loading
            try {
                val response = RetrofitClient.instance.getWithdrawalStatus(userId)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.status == "success") {
                        _withdrawalState.value = WithdrawalState.Success(body)
                    } else {
                        _withdrawalState.value = WithdrawalState.Error(body.status)
                    }
                } else {
                    _withdrawalState.value = WithdrawalState.Error("Failed to fetch withdrawal status")
                }
            } catch (e: Exception) {
                _withdrawalState.value = WithdrawalState.Error(e.message ?: "Network error occurred")
            }
        }
    }

    fun getTreatmentHistory(userId: Int, animalType: String? = null) {
        viewModelScope.launch {
            _historyState.value = HistoryState.Loading
            try {
                val response = RetrofitClient.instance.getTreatmentHistory(userId, animalType)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.status == "success") {
                        _historyState.value = HistoryState.Success(body.data)
                    } else {
                        _historyState.value = HistoryState.Error(body.status)
                    }
                } else {
                    _historyState.value = HistoryState.Error("Failed to fetch treatment history")
                }
            } catch (e: Exception) {
                _historyState.value = HistoryState.Error(e.message ?: "Network error occurred")
            }
        }
    }

    fun resetTreatmentState() {
        _treatmentState.value = TreatmentState.Idle
    }
}
