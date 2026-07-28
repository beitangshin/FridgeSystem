package com.fridgesystem.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "compartments",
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
data class CompartmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fridgeId: Long,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long
)
