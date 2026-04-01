package com.simats.residuesafe.api

import com.simats.residuesafe.AlertItemData

data class AlertResponse(
    val status: String,
    val data: List<AlertItemData>? = null,
    val message: String? = null
)
