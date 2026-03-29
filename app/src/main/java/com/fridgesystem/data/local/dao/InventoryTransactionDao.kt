package com.fridgesystem.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.fridgesystem.data.local.entity.InventoryTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryTransactionDao {
    @Query("SELECT * FROM inventory_transactions WHERE fridgeId = :fridgeId ORDER BY createdAt DESC")
    fun observeByFridge(fridgeId: Long): Flow<List<InventoryTransactionEntity>>

    @Query("SELECT * FROM inventory_transactions WHERE foodItemId = :foodItemId ORDER BY createdAt DESC")
    fun observeByFood(foodItemId: Long): Flow<List<InventoryTransactionEntity>>

    @Query(
        """
        SELECT * FROM inventory_transactions
        WHERE fridgeId = :fridgeId
        AND (:start IS NULL OR createdAt >= :start)
        AND (:end IS NULL OR createdAt <= :end)
        ORDER BY createdAt DESC
        """
    )
    fun observeByFridgeAndRange(fridgeId: Long, start: Long?, end: Long?): Flow<List<InventoryTransactionEntity>>

    @Query(
        """
        SELECT * FROM inventory_transactions
        WHERE fridgeId = :fridgeId AND compartmentId = :compartmentId
        AND (:start IS NULL OR createdAt >= :start)
        AND (:end IS NULL OR createdAt <= :end)
        ORDER BY createdAt DESC
        """
    )
    fun observeByCompartmentAndRange(
        fridgeId: Long,
        compartmentId: Long,
        start: Long?,
        end: Long?
    ): Flow<List<InventoryTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(transaction: InventoryTransactionEntity): Long

    @Query("DELETE FROM inventory_transactions WHERE fridgeId = :fridgeId")
    suspend fun deleteByFridge(fridgeId: Long)
}
