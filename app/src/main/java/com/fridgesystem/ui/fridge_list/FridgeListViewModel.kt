package com.fridgesystem.ui.fridge_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgesystem.data.repository.FridgeRepository
import com.fridgesystem.domain.model.Fridge
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FridgeListUiState(
    val fridges: List<Fridge> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class FridgeListViewModel @Inject constructor(
    private val repository: FridgeRepository
) : ViewModel() {
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FridgeListUiState> = combine(
        repository.observeFridges(),
        errorMessage
    ) { fridges, message ->
        FridgeListUiState(fridges = fridges, errorMessage = message)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FridgeListUiState())

    fun createFridge(name: String) {
        launchCatching { repository.createFridge(name) }
    }

    fun renameFridge(fridgeId: Long, name: String) {
        launchCatching { repository.renameFridge(fridgeId, name) }
    }

    fun deleteFridge(fridgeId: Long) {
        launchCatching { repository.deleteFridge(fridgeId) }
    }

    fun clearError() {
        errorMessage.value = null
    }

    private fun launchCatching(block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { block() }.onFailure { errorMessage.value = it.message ?: "操作失败" }
        }
    }
}
