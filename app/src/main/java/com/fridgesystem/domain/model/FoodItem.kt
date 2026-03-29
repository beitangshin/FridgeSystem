package com.fridgesystem.domain.model

import com.fridgesystem.data.model.UnitType

data class FoodItem(
    val id: Long,
    val fridgeId: Long,
    val compartmentId: Long,
    val compartmentName: String? = null,
    val name: String,
    val quantity: Double,
    val unit: UnitType,
    val category: String?,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long
)
