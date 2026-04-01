package com.simats.residuesafe.api

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import com.simats.residuesafe.FarmData

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("confirm_password") val confirmPassword: String,
    @SerializedName("farm_name") val farmName: String
)

data class RegisterResponse(
    val status: String,
    val message: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val status: String,
    val message: String,
    val user: User? = null
)

data class User(
    val id: Int,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    @SerializedName("farm_name") val farmName: String
)

data class AdminLoginResponse(
    val status: String,
    val message: String,
    val data: AdminData? = null
)

data class AdminData(
    @SerializedName("admin_id") val adminId: Int,
    val email: String
)

data class ForgotPasswordRequest(
    val email: String
)

data class VerifyOtpRequest(
    val email: String,
    val otp: String
)

data class ResetPasswordRequest(
    val email: String,
    @SerializedName("new_password") val newPassword: String,
    @SerializedName("confirm_password") val confirmPassword: String
)

data class AdminDashboardResponse(
    val status: String,
    val message: String? = null,
    val stats: AdminStats? = null,
    @SerializedName("recent_farms") val recentFarms: List<FarmData>? = null
)

data class AdminStats(
    @SerializedName("total_farms") val totalFarms: String? = "0",
    @SerializedName("total_animals") val totalAnimals: String? = "0",
    @SerializedName("active_treatments") val activeTreatments: String? = "0"
)

data class AdminFarmListResponse(
    val status: String,
    val count: Int? = 0,
    val data: List<FarmData>? = null
)

data class DrugListResponse(
    val status: String,
    val data: List<com.simats.residuesafe.DrugData>? = null
)

data class AddDrugRequest(
    val name: String,
    val species: String,
    @SerializedName("meat_withdrawal") val meatWithdrawal: String,
    @SerializedName("milk_withdrawal") val milkWithdrawal: String,
    @SerializedName("eggs_withdrawal") val eggsWithdrawal: String
)

data class EditDrugRequest(
    val name: String,
    val species: String,
    val meat: String,
    val milk: String,
    val eggs: String
)

data class AdminUpdateProfileRequest(
    @SerializedName("current_email") val currentEmail: String,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    val phone: String,
    val organization: String,
    val position: String,
    val location: String
)
