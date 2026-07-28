package com.fridgesystem.domain.model

data class CompartmentSummary(
    val compartment: Compartment,
    val itemCount: Int,
    val totalQuantity: Double
)
