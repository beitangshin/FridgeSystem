package com.fridgesystem.domain.model

data class Compartment(
    val id: Long,
    val fridgeId: Long,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long
)
