package com.fridgesystem.domain.usecase

import com.fridgesystem.data.local.entity.CompartmentEntity
import com.fridgesystem.data.local.entity.FoodItemEntity
import com.fridgesystem.data.local.entity.FridgeEntity
import com.fridgesystem.data.model.UnitType
import com.fridgesystem.domain.model.FoodSearchResult
import com.fridgesystem.domain.model.VocabularyEntry

class SearchIndexBuilder {
    fun buildSearchResults(
        query: String,
        foods: List<FoodItemEntity>,
        fridges: List<FridgeEntity>,
        compartments: List<CompartmentEntity>
    ): List<FoodSearchResult> {
        val normalizedQuery = query.trim().lowercase()
        val fridgeNames = fridges.associate { it.id to it.name }
        val compartmentNames = compartments.associate { it.id to it.name }

        return foods.map { food ->
            FoodSearchResult(
                foodId = food.id,
                foodName = food.name,
                quantity = food.quantity,
                unit = UnitType.fromStorage(food.unit),
                fridgeId = food.fridgeId,
                fridgeName = fridgeNames[food.fridgeId].orEmpty(),
                compartmentName = compartmentNames[food.compartmentId],
                category = food.category,
                note = food.note
            )
        }.filter { item ->
            normalizedQuery.isBlank() || listOfNotNull(
                item.foodName,
                item.fridgeName,
                item.compartmentName,
                item.category,
                item.note
            ).any { it.contains(normalizedQuery, ignoreCase = true) }
        }.sortedBy { it.foodName.lowercase() }
    }

    fun buildVocabulary(
        foods: List<FoodItemEntity>,
        fridges: List<FridgeEntity>,
        compartments: List<CompartmentEntity>
    ): List<VocabularyEntry> {
        val fridgeNames = fridges.associate { it.id to it.name }
        val compartmentNames = compartments.associate { it.id to it.name }

        return foods.groupBy { it.name.trim() }
            .map { (term, entries) ->
                VocabularyEntry(
                    term = term,
                    usageCount = entries.size,
                    locations = entries.map { food ->
                        val fridgeName = fridgeNames[food.fridgeId].orEmpty()
                        val compartmentName = compartmentNames[food.compartmentId]
                        if (compartmentName.isNullOrBlank()) fridgeName else "$fridgeName / $compartmentName"
                    }.distinct().sorted()
                )
            }
            .sortedBy { it.term.lowercase() }
    }
}
