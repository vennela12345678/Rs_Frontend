package com.simats.residuesafe.api

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

sealed class AnimalState {
    object Idle : AnimalState()
    object Loading : AnimalState()
    data class Success(val message: String) : AnimalState()
    data class ListLoaded(val animals: List<AnimalListData>) : AnimalState()
    data class SummaryLoaded(val summary: DashboardSummaryResponse) : AnimalState()
    data class Error(val message: String) : AnimalState()
}

class AnimalViewModel : ViewModel() {
    private val _animalState = MutableStateFlow<AnimalState>(AnimalState.Idle)
    val animalState: StateFlow<AnimalState> = _animalState

    private val _summaryState = MutableStateFlow<AnimalState>(AnimalState.Idle)
    val summaryState: StateFlow<AnimalState> = _summaryState

    private val apiService by lazy { RetrofitClient.instance }

    fun addAnimal(request: AddAnimalRequest) {
        viewModelScope.launch {
            _animalState.value = AnimalState.Loading
            try {
                val response = apiService.addAnimal(request)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.status == "success") {
                        _animalState.value = AnimalState.Success(body.message)
                    } else {
                        _animalState.value = AnimalState.Error(body?.message ?: "Failed to add animal")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val message = parseErrorMessage(errorBody)
                    _animalState.value = AnimalState.Error(message)
                }
            } catch (e: Exception) {
                _animalState.value = AnimalState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    fun getAllAnimals(userId: Int) {
        viewModelScope.launch {
            _animalState.value = AnimalState.Loading
            try {
                val response = apiService.getAllAnimals(userId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.status == "success") {
                        _animalState.value = AnimalState.ListLoaded(body.data)
                    } else {
                        _animalState.value = AnimalState.Error("Failed to fetch animals")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val message = parseErrorMessage(errorBody)
                    _animalState.value = AnimalState.Error(message)
                }
            } catch (e: Exception) {
                _animalState.value = AnimalState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    fun getDashboardSummary(userId: Int) {
        viewModelScope.launch {
            _summaryState.value = AnimalState.Loading
            try {
                val response = apiService.getDashboardSummary(userId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.status == "success") {
                        _summaryState.value = AnimalState.SummaryLoaded(body)
                    } else {
                        _summaryState.value = AnimalState.Error(body?.status ?: "Failed to fetch dashboard summary")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val message = parseErrorMessage(errorBody)
                    _summaryState.value = AnimalState.Error(message)
                }
            } catch (e: Exception) {
                _summaryState.value = AnimalState.Error("Network error: ${e.localizedMessage}")
            }
        }
    }

    fun resetState() {
        _animalState.value = AnimalState.Idle
    }

    private fun parseErrorMessage(errorBody: String?): String {
        return try {
            JSONObject(errorBody ?: "{}").getString("message")
        } catch (e: Exception) {
            "An unexpected error occurred"
        }
    }
}
