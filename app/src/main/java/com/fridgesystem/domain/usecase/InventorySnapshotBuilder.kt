package com.fridgesystem.domain.usecase

import com.fridgesystem.domain.model.Compartment
import com.fridgesystem.domain.model.FoodItem
import com.fridgesystem.domain.model.Fridge
import com.fridgesystem.domain.model.InventorySyncBox
import com.fridgesystem.domain.model.InventorySyncItem
import com.fridgesystem.domain.model.InventorySyncSnapshot
import com.fridgesystem.domain.model.InventorySyncStorage
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InventorySnapshotBuilder @Inject constructor() {
    fun build(
        appVersion: String,
        fridges: List<Fridge>,
        compartments: List<Compartment>,
        foods: List<FoodItem>,
        exportedAtMillis: Long = System.currentTimeMillis()
    ): InventorySyncSnapshot {
        val boxesByStorage = compartments.groupBy { it.fridgeId }
        val itemsByBox = foods.groupBy { it.compartmentId }

        return InventorySyncSnapshot(
            exportedAt = Instant.ofEpochMilli(exportedAtMillis).toString(),
            appVersion = appVersion,
            storages = fridges.map { fridge ->
                InventorySyncStorage(
                    id = fridge.id,
                    name = fridge.name,
                    boxes = boxesByStorage[fridge.id].orEmpty().map { compartment ->
                        InventorySyncBox(
                            id = compartment.id,
                            name = compartment.name,
                            items = itemsByBox[compartment.id].orEmpty().map { food ->
                                InventorySyncItem(
                                    id = food.id,
                                    name = food.name,
                                    quantity = food.quantity,
                                    unit = food.unit.displayName,
                                    category = food.category,
                                    note = food.note,
                                    updatedAt = food.updatedAt
                                )
                            }.sortedBy { it.name.lowercase() }
                        )
                    }.sortedBy { it.name.lowercase() }
                )
            }
        )
    }
}
