package com.fridgesystem.data.sync

data class RemoteInventoryChange(
    val seq: Long,
    val type: String,
    val createdAtMs: Long,
    val storageName: String? = null,
    val boxName: String? = null,
    val targetBoxName: String? = null,
    val itemName: String? = null,
    val quantity: Double? = null,
    val unit: String? = null,
    val category: String? = null,
    val note: String? = null
)

data class RemoteInventorySyncResponse(
    val latestChangeSeq: Long,
    val changes: List<RemoteInventoryChange>
)
