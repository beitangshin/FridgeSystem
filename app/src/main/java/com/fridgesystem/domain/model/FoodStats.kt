package com.fridgesystem.domain.model

data class FoodStats(
    val foodItemId: Long,
    val totalIn: Double,
    val totalOut: Double,
    val currentQuantity: Double
)
