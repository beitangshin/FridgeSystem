package com.fridgesystem.ui.stats

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgesystem.data.repository.FridgeRepository
import com.fridgesystem.domain.model.FoodItem
import com.fridgesystem.domain.model.InventoryTransaction
import com.fridgesystem.domain.model.TimeRange
import com.fridgesystem.domain.usecase.TimeRangeFactory
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

enum class StatsRange {
    TODAY,
    WEEK,
    MONTH,
    ALL
}

data class StatsUiState(
    val foods: List<FoodItem> = emptyList(),
    val transactions: List<InventoryTransaction> = emptyList(),
    val overallQuantity: Double = 0.0,
    val selectedRange: StatsRange = StatsRange.ALL
)

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: FridgeRepository,
    private val timeRangeFactory: TimeRangeFactory
) : ViewModel() {
    private val fridgeId: Long = checkNotNull(savedStateHandle["fridgeId"])
    private val selectedRange = MutableStateFlow(StatsRange.ALL)

    val uiState: StateFlow<StatsUiState> = combine(
        repository.observeFoodItems(fridgeId),
        repository.observeOverallInventory(fridgeId),
        selectedRange.flatMapLatest { repository.observeTransactionsForFridge(fridgeId, it.toTimeRange()) },
        selectedRange
    ) { foods, overall, transactions, range ->
        StatsUiState(
            foods = foods,
            transactions = transactions,
            overallQuantity = overall,
            selectedRange = range
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    fun selectRange(range: StatsRange) {
        selectedRange.value = range
    }

    private fun StatsRange.toTimeRange(): TimeRange = when (this) {
        StatsRange.TODAY -> timeRangeFactory.today()
        StatsRange.WEEK -> timeRangeFactory.thisWeek()
        StatsRange.MONTH -> timeRangeFactory.thisMonth()
        StatsRange.ALL -> TimeRange(null, null)
    }
}
