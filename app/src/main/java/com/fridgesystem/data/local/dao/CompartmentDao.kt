package com.fridgesystem.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fridgesystem.data.local.entity.CompartmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompartmentDao {
    @Query("SELECT * FROM compartments ORDER BY name ASC")
    fun observeAll(): Flow<List<CompartmentEntity>>

    @Query("SELECT * FROM compartments WHERE fridgeId = :fridgeId ORDER BY name ASC")
    fun observeByFridge(fridgeId: Long): Flow<List<CompartmentEntity>>

    @Query("SELECT * FROM compartments WHERE id = :compartmentId LIMIT 1")
    suspend fun getById(compartmentId: Long): CompartmentEntity?

    @Query("SELECT * FROM compartments WHERE fridgeId = :fridgeId AND name = :name LIMIT 1")
    suspend fun getByFridgeAndName(fridgeId: Long, name: String): CompartmentEntity?

    @Query("SELECT * FROM compartments ORDER BY name ASC")
    suspend fun getAll(): List<CompartmentEntity>

    @Query("SELECT * FROM compartments WHERE fridgeId = :fridgeId ORDER BY name ASC LIMIT 1")
    suspend fun getFirstByFridge(fridgeId: Long): CompartmentEntity?

    @Query("SELECT COUNT(*) FROM compartments WHERE fridgeId = :fridgeId")
    suspend fun countByFridge(fridgeId: Long): Int

    @Query("SELECT EXISTS(SELECT 1 FROM compartments WHERE fridgeId = :fridgeId AND name = :name AND id != :excludeId)")
    suspend fun existsName(fridgeId: Long, name: String, excludeId: Long = -1): Boolean

    @Query("SELECT COUNT(*) FROM food_items WHERE compartmentId = :compartmentId")
    suspend fun countFoodItems(compartmentId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(compartment: CompartmentEntity): Long

    @Update
    suspend fun update(compartment: CompartmentEntity)

    @Delete
    suspend fun delete(compartment: CompartmentEntity)
}
