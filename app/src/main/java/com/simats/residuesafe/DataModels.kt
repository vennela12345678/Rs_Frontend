package com.simats.residuesafe
import com.google.gson.annotations.SerializedName

data class AnimalStat(
    val label: String,
    val count: String,
    val imageUrl: String
)

data class AnimalRecord(
    val id: String,
    val name: String,
    val breed: String,
    val age: String,
    val species: String,
    val weight: String,
    val status: String,
    val imageUrl: String
)

data class FarmData(
    val name: String? = "",
    val animals: String? = "",
    val owner: String? = "",
    val region: String? = ""
)

data class TreatmentRecord(
    val id: String,
    val type: String,
    val status: String,
    val date: String,
    val drug: String,
    val dosage: String,
    val safeDateMilk: String,
    val safeDateMeat: String,
    val safeDateEggs: String,
    val notes: String,
    val animalImageUrl: String
)

enum class AlertType { SUCCESS, WARNING, INFO }

data class AlertItemData(
    val title: String,
    val message: String,
    val animalId: String?,
    val timeAgo: String,
    val type: AlertType,
    val isUnread: Boolean
)

data class AnimalListItemData(
    val id: String,
    val species: String,
    val age: String,
    val status: String,
    val imageUrl: String
)

data class DrugData(
    val name: String? = "",
    @SerializedName("activeIngredient") val activeIngredient: String? = "N/A",
    @SerializedName("manufacturer") val manufacturer: String? = "N/A",
    @SerializedName("meatWithdrawal") val meatWithdrawal: String? = "0",
    @SerializedName("milkWithdrawal") val milkWithdrawal: String? = "0",
    @SerializedName("eggsWithdrawal") val eggsWithdrawal: String? = "NA",
    val species: String? = "All Species"
)
