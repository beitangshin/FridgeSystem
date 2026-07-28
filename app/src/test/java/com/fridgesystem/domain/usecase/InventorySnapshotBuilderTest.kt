package com.fridgesystem.domain.usecase

import com.fridgesystem.data.model.UnitType
import com.fridgesystem.domain.model.Compartment
import com.fridgesystem.domain.model.FoodItem
import com.fridgesystem.domain.model.Fridge
import org.junit.Assert.assertEquals
import org.junit.Test

class InventorySnapshotBuilderTest {
    private val builder = InventorySnapshotBuilder()

    @Test
    fun `build preserves storage box and item hierarchy`() {
        val snapshot = builder.build(
            appVersion = "1.0",
            fridges = listOf(
                Fridge(id = 1, name = "Kitchen", createdAt = 0, updatedAt = 0)
            ),
            compartments = listOf(
                Compartment(id = 10, fridgeId = 1, name = "Top Shelf", createdAt = 0, updatedAt = 0)
            ),
            foods = listOf(
                FoodItem(
                    id = 100,
                    fridgeId = 1,
                    compartmentId = 10,
                    name = "Milk",
                    quantity = 2.0,
                    unit = UnitType.BOTTLE,
                    category = "Drink",
                    note = "Fresh",
                    createdAt = 0,
                    updatedAt = 123
                )
            ),
            exportedAtMillis = 0
        )

        assertEquals("1970-01-01T00:00:00Z", snapshot.exportedAt)
        assertEquals("Kitchen", snapshot.storages.single().name)
        assertEquals("Top Shelf", snapshot.storages.single().boxes.single().name)
        val item = snapshot.storages.single().boxes.single().items.single()
        assertEquals("Milk", item.name)
        assertEquals(UnitType.BOTTLE.displayName, item.unit)
    }
}
