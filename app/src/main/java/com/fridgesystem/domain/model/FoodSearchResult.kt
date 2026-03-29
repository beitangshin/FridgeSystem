package com.fridgesystem.domain.model

import com.fridgesystem.data.model.UnitType

data class FoodSearchResult(
    val foodId: Long,
    val foodName: String,
    val quantity: Double,
    val unit: UnitType,
    val fridgeId: Long,
    val fridgeName: String,
    val compartmentName: String?,
    val category: String?,
    val note: String?
)
