package com.fridgesystem.data.repository

import androidx.room.withTransaction
import com.fridgesystem.data.local.AppDatabase
import com.fridgesystem.data.local.entity.FoodItemEntity
import com.fridgesystem.data.local.entity.FridgeEntity
import com.fridgesystem.data.local.entity.InventoryTransactionEntity
import com.fridgesystem.data.model.TransactionType
import com.fridgesystem.data.model.UnitType
import com.fridgesystem.domain.model.FoodItem
import com.fridgesystem.domain.model.FoodStats
import com.fridgesystem.domain.model.Fridge
import com.fridgesystem.domain.model.InventoryTransaction
import com.fridgesystem.domain.model.TimeRange
import com.fridgesystem.domain.usecase.InventoryRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.absoluteValue

@Singleton
class FridgeRepository @Inject constructor(
    private val database: AppDatabase,
    private val inventoryRules: InventoryRules
) {
    private val fridgeDao = database.fridgeDao()
    private val foodItemDao = database.foodItemDao()
    private val transactionDao = database.inventoryTransactionDao()

    fun observeFridges(): Flow<List<Fridge>> = fridgeDao.observeFridges().map { items ->
        items.map { it.toDomain() }
    }

    fun observeFridge(fridgeId: Long): Flow<Fridge?> = fridgeDao.observeFridge(fridgeId).map { it?.toDomain() }

    fun observeFoodItems(fridgeId: Long): Flow<List<FoodItem>> = foodItemDao.observeByFridge(fridgeId).map { items ->
        items.map { it.toDomain() }
    }

    fun observeFoodItem(foodId: Long): Flow<FoodItem?> = foodItemDao.observeById(foodId).map { it?.toDomain() }

    fun observeTransactionsForFood(foodId: Long): Flow<List<InventoryTransaction>> =
        transactionDao.observeByFood(foodId).map { items -> items.map { it.toDomain() } }

    fun observeTransactionsForFridge(fridgeId: Long, range: TimeRange): Flow<List<InventoryTransaction>> =
        transactionDao.observeByFridgeAndRange(fridgeId, range.start, range.end)
            .map { items -> items.map { it.toDomain() } }

    fun observeFoodStats(foodId: Long): Flow<FoodStats?> {
        return combine(
            foodItemDao.observeById(foodId),
            transactionDao.observeByFood(foodId)
        ) { item, transactions ->
            item?.let {
                val totalIn = transactions.filter { tx -> tx.type == TransactionType.IN.name }.sumOf { tx -> tx.delta }
                val totalOut = transactions.filter { tx -> tx.type == TransactionType.OUT.name }.sumOf { tx -> tx.delta.absoluteValue }
                FoodStats(
                    foodItemId = foodId,
                    totalIn = totalIn,
                    totalOut = totalOut,
                    currentQuantity = it.quantity
                )
            }
        }
    }

    fun observeOverallInventory(fridgeId: Long): Flow<Double> = foodItemDao.observeByFridge(fridgeId).map { items ->
        items.sumOf { it.quantity }
    }

    suspend fun createFridge(name: String) {
        inventoryRules.validateFridgeName(name)
        val now = System.currentTimeMillis()
        fridgeDao.insert(
            FridgeEntity(
                name = name.trim(),
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun renameFridge(fridgeId: Long, name: String) {
        inventoryRules.validateFridgeName(name)
        val current = requireNotNull(fridgeDao.getById(fridgeId))
        fridgeDao.update(current.copy(name = name.trim(), updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteFridge(fridgeId: Long) {
        database.withTransaction {
            transactionDao.deleteByFridge(fridgeId)
            fridgeDao.getById(fridgeId)?.let { fridgeDao.delete(it) }
        }
    }

    suspend fun upsertFood(
        fridgeId: Long,
        foodId: Long?,
        name: String,
        quantity: Double,
        unit: UnitType,
        category: String?,
        note: String?
    ): Long {
        inventoryRules.validateFoodInput(name = name, quantity = quantity, unit = unit)
        if (foodItemDao.existsName(fridgeId, name.trim(), foodId ?: -1)) {
            throw IllegalArgumentException("同一冰箱内食物名称必须唯一")
        }
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val existing = foodId?.let { foodItemDao.getById(it) }
            if (existing == null) {
                val insertedId = foodItemDao.insert(
                    FoodItemEntity(
                        fridgeId = fridgeId,
                        name = name.trim(),
                        quantity = quantity,
                        unit = unit.name,
                        category = category?.takeIf { it.isNotBlank() }?.trim(),
                        note = note?.takeIf { it.isNotBlank() }?.trim(),
                        createdAt = now,
                        updatedAt = now
                    )
                )
                transactionDao.insert(
                    InventoryTransactionEntity(
                        fridgeId = fridgeId,
                        foodItemId = insertedId,
                        type = TransactionType.IN.name,
                        delta = quantity,
                        unit = unit.name,
                        note = "初始库存",
                        createdAt = now
                    )
                )
                insertedId
            } else {
                foodItemDao.update(
                    existing.copy(
                        name = name.trim(),
                        quantity = quantity,
                        unit = unit.name,
                        category = category?.takeIf { it.isNotBlank() }?.trim(),
                        note = note?.takeIf { it.isNotBlank() }?.trim(),
                        updatedAt = now
                    )
                )
                val delta = quantity - existing.quantity
                if (delta != 0.0 || existing.unit != unit.name) {
                    transactionDao.insert(
                        InventoryTransactionEntity(
                            fridgeId = fridgeId,
                            foodItemId = existing.id,
                            type = TransactionType.ADJUST.name,
                            delta = delta,
                            unit = unit.name,
                            note = "编辑库存",
                            createdAt = now
                        )
                    )
                }
                existing.id
            }
        }
    }

    suspend fun deleteFood(foodId: Long) {
        foodItemDao.getById(foodId)?.let { foodItemDao.delete(it) }
    }

    suspend fun applyInventoryChange(
        foodId: Long,
        type: TransactionType,
        amount: Double,
        note: String?
    ) {
        require(type != TransactionType.ADJUST) { "直接库存变更请使用编辑能力" }
        require(amount > 0) { "数量必须大于 0" }
        database.withTransaction {
            val current = requireNotNull(foodItemDao.getById(foodId))
            val nextQuantity = inventoryRules.calculateNextQuantity(current.quantity, type, amount)
            foodItemDao.update(current.copy(quantity = nextQuantity, updatedAt = System.currentTimeMillis()))
            transactionDao.insert(
                InventoryTransactionEntity(
                    fridgeId = current.fridgeId,
                    foodItemId = current.id,
                    type = type.name,
                    delta = if (type == TransactionType.OUT) -amount else amount,
                    unit = current.unit,
                    note = note?.takeIf { it.isNotBlank() }?.trim(),
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

}

private fun FridgeEntity.toDomain() = Fridge(
    id = id,
    name = name,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun FoodItemEntity.toDomain() = FoodItem(
    id = id,
    fridgeId = fridgeId,
    name = name,
    quantity = quantity,
    unit = UnitType.fromStorage(unit),
    category = category,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun InventoryTransactionEntity.toDomain() = InventoryTransaction(
    id = id,
    fridgeId = fridgeId,
    foodItemId = foodItemId,
    type = TransactionType.valueOf(type),
    delta = delta,
    unit = UnitType.fromStorage(unit),
    note = note,
    createdAt = createdAt
)
