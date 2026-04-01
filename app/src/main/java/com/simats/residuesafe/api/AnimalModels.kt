package com.simats.residuesafe.api

import com.google.gson.annotations.SerializedName

data class AddAnimalRequest(
    @SerializedName("user_id") val userId: Int,
    val species: String,
    @SerializedName("tag_id") val tagId: String,
    @SerializedName("animal_name") val animalName: String,
    val dob: String,
    val gender: String,
    val weight: Int,
    val breed: String
)

data class AnimalResponse(
    val status: String,
    val message: String
)

data class AnimalListData(
    @SerializedName("tag_id") val tagId: String,
    @SerializedName("animal_name") val animalName: String,
    val species: String,
    val breed: String,
    @SerializedName("weight_kg") val weightKg: Double,
    val dob: String,
    val gender: String
)

data class AnimalListResponse(
    val status: String,
    val data: List<AnimalListData>
)

data class DashboardSummaryResponse(
    val status: String,
    @SerializedName("total_animals") val totalAnimals: Int,
    @SerializedName("active_treatments") val activeTreatments: Int,
    @SerializedName("pending_alerts") val pendingAlerts: Int,
    @SerializedName("recent_treatments") val recentTreatments: List<RecentTreatment>
)

data class RecentTreatment(
    val id: String,
    val type: String,
    val date: String,
    val status: String
)
