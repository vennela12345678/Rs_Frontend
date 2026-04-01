package com.simats.residuesafe.api

data class AddTreatmentRequest(
    val user_id: Int,
    val animal_id: String,
    val animal_type: String,
    val drug_name: String,
    val dosage: String,
    val treatment_date: String,
    val notes: String
)

data class WithdrawalSummary(
    val meat_safe_on: String,
    val milk_safe_on: String,
    val egg_safe_on: String
)

data class AddTreatmentResponse(
    val status: String,
    val message: String,
    val withdrawal_summary: WithdrawalSummary?
)

data class WithdrawalRecord(
    val id: String,
    val type: String,
    val drug: String,
    val treatedDate: String,
    val safeDateMeat: String,
    val safeDateMilk: String?,
    val safeDateEggs: String?,
    val daysRemaining: Int,
    val isActive: Boolean
)

data class WithdrawalStatusResponse(
    val status: String,
    val active_withdrawals: Int,
    val safe_to_sell: Int,
    val data: List<WithdrawalRecord>
)

data class HistoryRecord(
    val id: String,
    val type: String,
    val status: String,
    val date: String,
    val drug: String,
    val dosage: String,
    val safeDateMilk: String?,
    val safeDateMeat: String,
    val safeDateEggs: String? = "N/A",
    val notes: String
)

data class TreatmentHistoryResponse(
    val status: String,
    val data: List<HistoryRecord>
)
