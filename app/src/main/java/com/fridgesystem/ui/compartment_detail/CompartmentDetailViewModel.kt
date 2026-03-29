package com.fridgesystem.ui.compartment_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgesystem.data.model.TransactionType
import com.fridgesystem.data.repository.FridgeRepository
import com.fridgesystem.domain.model.Compartment
import com.fridgesystem.domain.model.FoodItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CompartmentDetailUiState(
    val fridgeId: Long = 0,
    val compartment: Compartment? = null,
    val compartments: List<Compartment> = emptyList(),
    val foods: List<FoodItem> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null
)

@HiltViewModel
class CompartmentDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: FridgeRepository
) : ViewModel() {
    private val fridgeId: Long = checkNotNull(savedStateHandle["fridgeId"])
    private val compartmentId: Long = checkNotNull(savedStateHandle["compartmentId"])
    private val searchQuery = MutableStateFlow("")
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CompartmentDetailUiState> = combine(
        repository.observeCompartment(compartmentId),
        repository.observeCompartments(fridgeId),
        repository.observeFoodItemsInCompartment(fridgeId, compartmentId),
        searchQuery,
        errorMessage
    ) { compartment, compartments, foods, query, error ->
        CompartmentDetailUiState(
            fridgeId = fridgeId,
            compartment = compartment,
            compartments = compartments,
            foods = foods.filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) },
            searchQuery = query,
            errorMessage = error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CompartmentDetailUiState(fridgeId = fridgeId))

    fun updateSearchQuery(value: String) {
        searchQuery.value = value
    }

    fun applyChange(foodId: Long, type: TransactionType, amount: Double, note: String?) {
        viewModelScope.launch {
            runCatching { repository.applyInventoryChange(foodId, type, amount, note) }
                .onFailure { errorMessage.value = it.message ?: "Failed to update inventory" }
        }
    }

    fun moveFood(foodId: Long, targetCompartmentId: Long, note: String?) {
        viewModelScope.launch {
            runCatching { repository.moveFood(foodId, targetCompartmentId, note) }
                .onFailure { errorMessage.value = it.message ?: "Failed to move food" }
        }
    }

    fun deleteFood(foodId: Long) {
        viewModelScope.launch {
            runCatching { repository.deleteFood(foodId) }
                .onFailure { errorMessage.value = it.message ?: "Failed to delete food" }
        }
    }

    fun clearError() {
        errorMessage.value = null
    }
}
