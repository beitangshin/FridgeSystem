package com.fridgesystem.data.repository

import androidx.room.withTransaction
import com.fridgesystem.data.local.AppDatabase
import com.fridgesystem.data.local.entity.CompartmentEntity
import com.fridgesystem.data.local.entity.FoodItemEntity
import com.fridgesystem.data.local.entity.FridgeEntity
import com.fridgesystem.data.local.entity.InventoryTransactionEntity
import com.fridgesystem.data.model.TransactionType
import com.fridgesystem.data.model.UnitType
import com.fridgesystem.domain.model.Compartment
import com.fridgesystem.domain.model.CompartmentSummary
import com.fridgesystem.domain.model.FoodItem
import com.fridgesystem.domain.model.FoodSearchResult
import com.fridgesystem.domain.model.FoodStats
import com.fridgesystem.domain.model.Fridge
import com.fridgesystem.domain.model.InventoryTransaction
import com.fridgesystem.domain.model.TimeRange
import com.fridgesystem.domain.model.VocabularyEntry
import com.fridgesystem.domain.usecase.InventoryRules
import com.fridgesystem.domain.usecase.SearchIndexBuilder
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.absoluteValue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

@Singleton
class FridgeRepository @Inject constructor(
    private val database: AppDatabase,
    private val inventoryRules: InventoryRules
) {
    private val fridgeDao = database.fridgeDao()
    private val compartmentDao = database.compartmentDao()
    private val foodItemDao = database.foodItemDao()
    private val transactionDao = database.inventoryTransactionDao()
    private val searchIndexBuilder = SearchIndexBuilder()

    fun observeFridges(): Flow<List<Fridge>> =
        fridgeDao.observeFridges().map { items -> items.map { it.toDomain() } }

    fun observeFridge(fridgeId: Long): Flow<Fridge?> =
        fridgeDao.observeFridge(fridgeId).map { it?.toDomain() }

    fun observeCompartments(fridgeId: Long): Flow<List<Compartment>> =
        compartmentDao.observeByFridge(fridgeId).map { items -> items.map { it.toDomain() } }

    fun observeCompartment(compartmentId: Long): Flow<Compartment?> =
        combine(compartmentDao.observeAll(), fridgeDao.observeFridges()) { compartments, _ ->
            compartments.firstOrNull { it.id == compartmentId }?.toDomain()
        }

    fun observeCompartmentSummaries(fridgeId: Long): Flow<List<CompartmentSummary>> =
        combine(
            compartmentDao.observeByFridge(fridgeId),
            foodItemDao.observeByFridge(fridgeId)
        ) { compartments, foods ->
            compartments.map { compartment ->
                val items = foods.filter { it.compartmentId == compartment.id }
                CompartmentSummary(
                    compartment = compartment.toDomain(),
                    itemCount = items.size,
                    totalQuantity = items.sumOf { it.quantity }
                )
            }
        }

    fun observeFoodItemsInCompartment(fridgeId: Long, compartmentId: Long): Flow<List<FoodItem>> =
        combine(
            foodItemDao.observeByFridgeAndCompartment(fridgeId, compartmentId),
            compartmentDao.observeByFridge(fridgeId)
        ) { foods, compartments ->
            val compartmentNames = compartments.associate { it.id to it.name }
            foods.map { it.toDomain(compartmentNames[it.compartmentId]) }
        }

    fun observeFoodItems(fridgeId: Long): Flow<List<FoodItem>> =
        combine(
            foodItemDao.observeByFridge(fridgeId),
            compartmentDao.observeByFridge(fridgeId)
        ) { foods, compartments ->
            val compartmentNames = compartments.associate { it.id to it.name }
            foods.map { it.toDomain(compartmentNames[it.compartmentId]) }
        }

    fun observeFoodItem(foodId: Long): Flow<FoodItem?> =
        combine(
            foodItemDao.observeById(foodId),
            compartmentDao.observeAll()
        ) { item, compartments ->
            item?.let { entity ->
                entity.toDomain(compartments.firstOrNull { it.id == entity.compartmentId }?.name)
            }
        }

    fun observeGlobalFoodSearch(query: String): Flow<List<FoodSearchResult>> =
        combine(
            foodItemDao.observeAll(),
            fridgeDao.observeFridges(),
            compartmentDao.observeAll()
        ) { foods, fridges, compartments ->
            searchIndexBuilder.buildSearchResults(query, foods, fridges, compartments)
        }

    fun observeVocabulary(): Flow<List<VocabularyEntry>> =
        combine(
            foodItemDao.observeAll(),
            fridgeDao.observeFridges(),
            compartmentDao.observeAll()
        ) { foods, fridges, compartments ->
            searchIndexBuilder.buildVocabulary(foods, fridges, compartments)
        }

    fun observeTransactionsForFood(foodId: Long): Flow<List<InventoryTransaction>> =
        transactionDao.observeByFood(foodId).map { items -> items.map { it.toDomain() } }

    fun observeTransactionsForFridge(fridgeId: Long, range: TimeRange): Flow<List<InventoryTransaction>> =
        transactionDao.observeByFridgeAndRange(fridgeId, range.start, range.end)
            .map { items -> items.map { it.toDomain() } }

    fun observeFoodStats(foodId: Long): Flow<FoodStats?> =
        combine(
            foodItemDao.observeById(foodId),
            transactionDao.observeByFood(foodId)
        ) { item, transactions ->
            item?.let {
                val totalIn = transactions
                    .filter { tx -> tx.type == TransactionType.IN.name }
                    .sumOf { tx -> tx.delta }
                val totalOut = transactions
                    .filter { tx -> tx.type == TransactionType.OUT.name }
                    .sumOf { tx -> tx.delta.absoluteValue }
                FoodStats(
                    foodItemId = foodId,
                    totalIn = totalIn,
                    totalOut = totalOut,
                    currentQuantity = it.quantity
                )
            }
        }

    fun observeOverallInventory(fridgeId: Long): Flow<Double> =
        foodItemDao.observeByFridge(fridgeId).map { items -> items.sumOf { it.quantity } }

    suspend fun createFridge(name: String) {
        inventoryRules.validateFridgeName(name)
        val now = System.currentTimeMillis()
        val fridgeId = fridgeDao.insert(
            FridgeEntity(
                name = name.trim(),
                createdAt = now,
                updatedAt = now
            )
        )
        compartmentDao.insert(
            CompartmentEntity(
                fridgeId = fridgeId,
                name = "Default",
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

    suspend fun createCompartment(fridgeId: Long, name: String): Long {
        inventoryRules.validateCompartmentName(name)
        if (compartmentDao.existsName(fridgeId, name.trim())) {
            throw IllegalArgumentException("Compartment name must be unique in a fridge")
        }
        val now = System.currentTimeMillis()
        return compartmentDao.insert(
            CompartmentEntity(
                fridgeId = fridgeId,
                name = name.trim(),
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun renameCompartment(compartmentId: Long, name: String) {
        inventoryRules.validateCompartmentName(name)
        val current = requireNotNull(compartmentDao.getById(compartmentId)) { "Compartment not found" }
        if (compartmentDao.existsName(current.fridgeId, name.trim(), current.id)) {
            throw IllegalArgumentException("Compartment name must be unique in a fridge")
        }
        compartmentDao.update(
            current.copy(
                name = name.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteCompartment(compartmentId: Long) {
        val current = requireNotNull(compartmentDao.getById(compartmentId)) { "Compartment not found" }
        require(compartmentDao.countFoodItems(compartmentId) == 0) { "Cannot delete a box that still contains items" }
        require(compartmentDao.countByFridge(current.fridgeId) > 1) { "At least one box must remain in a storage space" }
        compartmentDao.delete(current)
    }

    suspend fun upsertFood(
        fridgeId: Long,
        foodId: Long?,
        compartmentId: Long,
        name: String,
        quantity: Double,
        unit: UnitType,
        category: String?,
        note: String?
    ): Long {
        inventoryRules.validateFoodInput(name = name, quantity = quantity, unit = unit)
        if (foodItemDao.existsName(fridgeId, name.trim(), foodId ?: -1)) {
            throw IllegalArgumentException("Food name must be unique in a fridge")
        }

        val compartment = requireNotNull(compartmentDao.getById(compartmentId)) { "Compartment not found" }
        require(compartment.fridgeId == fridgeId) { "Compartment does not belong to this fridge" }

        val now = System.currentTimeMillis()
        return database.withTransaction {
            val existing = foodId?.let { foodItemDao.getById(it) }
            if (existing == null) {
                val insertedId = foodItemDao.insert(
                    FoodItemEntity(
                        fridgeId = fridgeId,
                        compartmentId = compartmentId,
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
                        compartmentId = compartmentId,
                        relatedCompartmentId = null,
                        type = TransactionType.IN.name,
                        delta = quantity,
                        unit = unit.name,
                        note = "Initial stock",
                        createdAt = now
                    )
                )
                insertedId
            } else {
                foodItemDao.update(
                    existing.copy(
                        compartmentId = compartmentId,
                        name = name.trim(),
                        quantity = quantity,
                        unit = unit.name,
                        category = category?.takeIf { it.isNotBlank() }?.trim(),
                        note = note?.takeIf { it.isNotBlank() }?.trim(),
                        updatedAt = now
                    )
                )

                val moved = existing.compartmentId != compartmentId
                val delta = quantity - existing.quantity
                if (delta != 0.0 || existing.unit != unit.name || moved) {
                    transactionDao.insert(
                        InventoryTransactionEntity(
                            fridgeId = fridgeId,
                            foodItemId = existing.id,
                            compartmentId = compartmentId,
                            relatedCompartmentId = if (moved) existing.compartmentId else null,
                            type = if (moved && delta == 0.0 && existing.unit == unit.name) {
                                TransactionType.MOVE.name
                            } else {
                                TransactionType.ADJUST.name
                            },
                            delta = if (moved && delta == 0.0 && existing.unit == unit.name) 0.0 else delta,
                            unit = unit.name,
                            note = if (moved && delta == 0.0 && existing.unit == unit.name) "Move food" else "Edit stock",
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
        require(type != TransactionType.ADJUST && type != TransactionType.MOVE) {
            "Direct quantity changes must use edit"
        }
        require(amount > 0) { "Amount must be greater than 0" }
        database.withTransaction {
            val current = requireNotNull(foodItemDao.getById(foodId))
            val nextQuantity = inventoryRules.calculateNextQuantity(current.quantity, type, amount)
            foodItemDao.update(current.copy(quantity = nextQuantity, updatedAt = System.currentTimeMillis()))
            transactionDao.insert(
                InventoryTransactionEntity(
                    fridgeId = current.fridgeId,
                    foodItemId = current.id,
                    compartmentId = current.compartmentId,
                    relatedCompartmentId = null,
                    type = type.name,
                    delta = if (type == TransactionType.OUT) -amount else amount,
                    unit = current.unit,
                    note = note?.takeIf { it.isNotBlank() }?.trim(),
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun moveFood(foodId: Long, targetCompartmentId: Long, note: String?) {
        database.withTransaction {
            val current = requireNotNull(foodItemDao.getById(foodId)) { "Food not found" }
            val target = requireNotNull(compartmentDao.getById(targetCompartmentId)) { "Target compartment not found" }
            require(target.fridgeId == current.fridgeId) { "Target compartment does not belong to this fridge" }
            require(target.id != current.compartmentId) { "Choose a different compartment" }

            foodItemDao.update(
                current.copy(
                    compartmentId = target.id,
                    updatedAt = System.currentTimeMillis()
                )
            )
            transactionDao.insert(
                InventoryTransactionEntity(
                    fridgeId = current.fridgeId,
                    foodItemId = current.id,
                    compartmentId = target.id,
                    relatedCompartmentId = current.compartmentId,
                    type = TransactionType.MOVE.name,
                    delta = 0.0,
                    unit = current.unit,
                    note = note?.takeIf { it.isNotBlank() }?.trim(),
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun getDefaultCompartmentId(fridgeId: Long): Long? = compartmentDao.getFirstByFridge(fridgeId)?.id
}

private fun CompartmentEntity.toDomain() = Compartment(
    id = id,
    fridgeId = fridgeId,
    name = name,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun FridgeEntity.toDomain() = Fridge(
    id = id,
    name = name,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun FoodItemEntity.toDomain(compartmentName: String? = null) = FoodItem(
    id = id,
    fridgeId = fridgeId,
    compartmentId = compartmentId,
    compartmentName = compartmentName,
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
    compartmentId = compartmentId,
    relatedCompartmentId = relatedCompartmentId,
    type = TransactionType.valueOf(type),
    delta = delta,
    unit = UnitType.fromStorage(unit),
    note = note,
    createdAt = createdAt
)
