package com.simats.residuesafe.api

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import com.simats.residuesafe.AlertItemData
import com.simats.residuesafe.utils.NotificationHelper
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AlertState {
    object Idle : AlertState()
    object Loading : AlertState()
    data class Success(val alerts: List<AlertItemData>) : AlertState()
    data class Error(val message: String) : AlertState()
}

class AlertsViewModel(application: Application) : AndroidViewModel(application) {
    private val _alertState = MutableStateFlow<AlertState>(AlertState.Idle)
    val alertState: StateFlow<AlertState> = _alertState
    
    // Keep track of which alerts have already been notified to avoid duplicates
    private val notifiedAlerts = mutableSetOf<String>()

    private val apiService by lazy { RetrofitClient.instance }

    fun getAlerts(userId: Int) {
        viewModelScope.launch {
            _alertState.value = AlertState.Loading
            try {
                val response = apiService.getAlerts(userId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.status == "success") {
                        val alerts = body.data ?: emptyList()
                        _alertState.value = AlertState.Success(alerts)
                        
                        if (alerts.isNotEmpty()) {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(getApplication(), "Received ${alerts.size} new alerts", Toast.LENGTH_SHORT).show()
                            }
                        }
                        
                        // Trigger system notifications for each alert only if not already notified
                        alerts.forEach { alert ->
                            val alertKey = "${alert.title}|${alert.message}|${alert.animalId}"
                            if (!notifiedAlerts.contains(alertKey)) {
                                NotificationHelper.showNotification(
                                    getApplication(),
                                    alert.title,
                                    alert.message
                                )
                                notifiedAlerts.add(alertKey)
                            }
                        }
                    } else {
                        _alertState.value = AlertState.Error(body?.message ?: "Failed to fetch alerts")
                    }
                } else {
                    _alertState.value = AlertState.Error("Error: ${response.code()}")
                }
            } catch (e: Exception) {
                _alertState.value = AlertState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }
}
