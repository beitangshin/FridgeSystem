package com.fridgesystem.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "food_items",
    foreignKeys = [
        ForeignKey(
            entity = FridgeEntity::class,
            parentColumns = ["id"],
            childColumns = ["fridgeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["fridgeId"]),
        Index(value = ["fridgeId", "name"], unique = true)
    ]
)
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fridgeId: Long,
    val name: String,
    val quantity: Double,
    val unit: String,
    val category: String?,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long
)
