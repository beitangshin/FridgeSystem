package com.fridgesystem.domain.model

data class InventorySyncSnapshot(
    val exportedAt: String,
    val appVersion: String,
    val storages: List<InventorySyncStorage>
)

data class InventorySyncStorage(
    val id: Long,
    val name: String,
    val boxes: List<InventorySyncBox>
)

data class InventorySyncBox(
    val id: Long,
    val name: String,
    val items: List<InventorySyncItem>
)

data class InventorySyncItem(
    val id: Long,
    val name: String,
    val quantity: Double,
    val unit: String,
    val category: String?,
    val note: String?,
    val updatedAt: Long
)
