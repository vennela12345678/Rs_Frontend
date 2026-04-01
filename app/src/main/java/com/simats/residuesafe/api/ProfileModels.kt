package com.simats.residuesafe.api

import com.google.gson.annotations.SerializedName

data class UpdateProfileRequest(
    @SerializedName("current_email") val currentEmail: String,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    @SerializedName("phone_number") val phoneNumber: String,
    @SerializedName("farm_name") val farmName: String
)

data class DeleteAccountRequest(
    val email: String,
    val confirmation: String = "DELETE"
)

data class ChangePasswordRequest(
    val email: String,
    @SerializedName("current_password") val currentPassword: String,
    @SerializedName("new_password") val newPassword: String,
    @SerializedName("confirm_password") val confirmPassword: String
)

data class BaseResponse(
    val status: String,
    val message: String
)
