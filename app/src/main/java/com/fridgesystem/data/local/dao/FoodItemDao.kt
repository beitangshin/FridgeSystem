package com.fridgesystem.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fridgesystem.data.local.entity.FoodItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodItemDao {
    @Query("SELECT * FROM food_items WHERE fridgeId = :fridgeId ORDER BY updatedAt DESC")
    fun observeByFridge(fridgeId: Long): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE fridgeId = :fridgeId AND compartmentId = :compartmentId ORDER BY updatedAt DESC")
    fun observeByFridgeAndCompartment(fridgeId: Long, compartmentId: Long): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE id = :foodId LIMIT 1")
    fun observeById(foodId: Long): Flow<FoodItemEntity?>

    @Query("SELECT * FROM food_items WHERE id = :foodId LIMIT 1")
    suspend fun getById(foodId: Long): FoodItemEntity?

    @Query("SELECT * FROM food_items WHERE fridgeId = :fridgeId AND name = :name LIMIT 1")
    suspend fun getByFridgeAndName(fridgeId: Long, name: String): FoodItemEntity?

    @Query("SELECT * FROM food_items ORDER BY updatedAt DESC")
    suspend fun getAll(): List<FoodItemEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM food_items WHERE fridgeId = :fridgeId AND name = :name AND id != :excludeId)")
    suspend fun existsName(fridgeId: Long, name: String, excludeId: Long = -1): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: FoodItemEntity): Long

    @Update
    suspend fun update(item: FoodItemEntity)

    @Delete
    suspend fun delete(item: FoodItemEntity)

    @Query("SELECT * FROM food_items ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<FoodItemEntity>>
}
