package com.fridgesystem.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fridgesystem.data.local.entity.FridgeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FridgeDao {
    @Query("SELECT * FROM fridges ORDER BY updatedAt DESC")
    fun observeFridges(): Flow<List<FridgeEntity>>

    @Query("SELECT * FROM fridges WHERE id = :id LIMIT 1")
    fun observeFridge(id: Long): Flow<FridgeEntity?>

    @Query("SELECT * FROM fridges WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FridgeEntity?

    @Query("SELECT * FROM fridges WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): FridgeEntity?

    @Query("SELECT * FROM fridges ORDER BY updatedAt DESC")
    suspend fun getAll(): List<FridgeEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(fridge: FridgeEntity): Long

    @Update
    suspend fun update(fridge: FridgeEntity)

    @Delete
    suspend fun delete(fridge: FridgeEntity)
}
