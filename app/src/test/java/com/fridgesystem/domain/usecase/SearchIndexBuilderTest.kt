package com.fridgesystem.domain.usecase

import com.fridgesystem.data.local.entity.CompartmentEntity
import com.fridgesystem.data.local.entity.FoodItemEntity
import com.fridgesystem.data.local.entity.FridgeEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchIndexBuilderTest {
    private val builder = SearchIndexBuilder()

    private val fridges = listOf(
        FridgeEntity(id = 1, name = "Kitchen Fridge", createdAt = 1, updatedAt = 1),
        FridgeEntity(id = 2, name = "Pantry Cabinet", createdAt = 1, updatedAt = 1)
    )
    private val compartments = listOf(
        CompartmentEntity(id = 10, fridgeId = 1, name = "Upper Box", createdAt = 1, updatedAt = 1),
        CompartmentEntity(id = 20, fridgeId = 2, name = "Dry Box", createdAt = 1, updatedAt = 1)
    )
    private val foods = listOf(
        FoodItemEntity(100, 1, 10, "Milk", 2.0, "BOTTLE", null, null, 1, 1),
        FoodItemEntity(200, 2, 20, "Pasta", 3.0, "BOX", "Staple", "Italian", 1, 1)
    )

    @Test
    fun `search returns location info`() {
        val results = builder.buildSearchResults("upper", foods, fridges, compartments)

        assertEquals(1, results.size)
        assertEquals("Kitchen Fridge", results.first().fridgeName)
        assertEquals("Upper Box", results.first().compartmentName)
    }

    @Test
    fun `vocabulary groups same term and returns storage path`() {
        val vocabulary = builder.buildVocabulary(
            foods = foods + FoodItemEntity(300, 1, 10, "Milk", 1.0, "BOTTLE", null, null, 1, 1),
            fridges = fridges,
            compartments = compartments
        )

        val milk = vocabulary.first { it.term == "Milk" }
        assertEquals(2, milk.usageCount)
        assertTrue(milk.locations.contains("Kitchen Fridge / Upper Box"))
    }
}
