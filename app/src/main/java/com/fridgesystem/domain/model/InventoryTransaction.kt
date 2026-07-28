package com.fridgesystem.domain.model

import com.fridgesystem.data.model.TransactionType
import com.fridgesystem.data.model.UnitType

data class InventoryTransaction(
    val id: Long,
    val fridgeId: Long,
    val foodItemId: Long,
    val compartmentId: Long?,
    val relatedCompartmentId: Long?,
    val type: TransactionType,
    val delta: Double,
    val unit: UnitType,
    val note: String?,
    val createdAt: Long
)
