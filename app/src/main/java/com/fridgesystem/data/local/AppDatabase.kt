package com.fridgesystem.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.fridgesystem.data.local.dao.CompartmentDao
import com.fridgesystem.data.local.dao.FoodItemDao
import com.fridgesystem.data.local.dao.FridgeDao
import com.fridgesystem.data.local.dao.InventoryTransactionDao
import com.fridgesystem.data.local.entity.CompartmentEntity
import com.fridgesystem.data.local.entity.FoodItemEntity
import com.fridgesystem.data.local.entity.FridgeEntity
import com.fridgesystem.data.local.entity.InventoryTransactionEntity

@Database(
    entities = [FridgeEntity::class, CompartmentEntity::class, FoodItemEntity::class, InventoryTransactionEntity::class],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fridgeDao(): FridgeDao
    abstract fun compartmentDao(): CompartmentDao
    abstract fun foodItemDao(): FoodItemDao
    abstract fun inventoryTransactionDao(): InventoryTransactionDao
}
