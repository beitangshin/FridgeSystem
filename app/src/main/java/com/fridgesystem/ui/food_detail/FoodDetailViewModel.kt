package com.fridgesystem.ui.food_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgesystem.data.repository.FridgeRepository
import com.fridgesystem.domain.model.Compartment
import com.fridgesystem.domain.model.FoodItem
import com.fridgesystem.domain.model.FoodStats
import com.fridgesystem.domain.model.InventoryTransaction
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class FoodDetailUiState(
    val food: FoodItem? = null,
    val compartments: List<Compartment> = emptyList(),
    val stats: FoodStats? = null,
    val transactions: List<InventoryTransaction> = emptyList()
)

@HiltViewModel
class FoodDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: FridgeRepository
) : ViewModel() {
    private val foodId: Long = checkNotNull(savedStateHandle["foodId"])

    val uiState: StateFlow<FoodDetailUiState> = combine(
        repository.observeFoodItem(foodId),
        repository.observeFoodStats(foodId),
        repository.observeTransactionsForFood(foodId)
    ) { food, stats, transactions ->
        FoodDetailUiState(
            food = food,
            compartments = emptyList(),
            stats = stats,
            transactions = transactions
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FoodDetailUiState())
}
