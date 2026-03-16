package com.fridgesystem.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.fridgesystem.data.local.dao.FoodItemDao
import com.fridgesystem.data.local.dao.FridgeDao
import com.fridgesystem.data.local.dao.InventoryTransactionDao
import com.fridgesystem.data.local.entity.FoodItemEntity
import com.fridgesystem.data.local.entity.FridgeEntity
import com.fridgesystem.data.local.entity.InventoryTransactionEntity

@Database(
    entities = [FridgeEntity::class, FoodItemEntity::class, InventoryTransactionEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fridgeDao(): FridgeDao
    abstract fun foodItemDao(): FoodItemDao
    abstract fun inventoryTransactionDao(): InventoryTransactionDao
}
