package com.fridgesystem.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "inventory_transactions",
    foreignKeys = [
        ForeignKey(
            entity = FridgeEntity::class,
            parentColumns = ["id"],
            childColumns = ["fridgeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["fridgeId"]), Index(value = ["foodItemId"]), Index(value = ["createdAt"])]
)
data class InventoryTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fridgeId: Long,
    val foodItemId: Long,
    val compartmentId: Long?,
    val relatedCompartmentId: Long?,
    val type: String,
    val delta: Double,
    val unit: String,
    val note: String?,
    val createdAt: Long
)
