package com.fridgesystem.ui.fridge_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgesystem.data.repository.FridgeRepository
import com.fridgesystem.domain.model.CompartmentSummary
import com.fridgesystem.domain.model.Fridge
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FridgeDetailUiState(
    val fridge: Fridge? = null,
    val compartments: List<CompartmentSummary> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class FridgeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: FridgeRepository
) : ViewModel() {
    private val fridgeId: Long = checkNotNull(savedStateHandle["fridgeId"])
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FridgeDetailUiState> = combine(
        repository.observeFridge(fridgeId),
        repository.observeCompartmentSummaries(fridgeId),
        errorMessage
    ) { fridge, compartments, error ->
        FridgeDetailUiState(
            fridge = fridge,
            compartments = compartments,
            errorMessage = error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FridgeDetailUiState())

    fun createCompartment(name: String) {
        viewModelScope.launch {
            runCatching { repository.createCompartment(fridgeId, name) }
                .onFailure { errorMessage.value = it.message ?: "Failed to create compartment" }
        }
    }

    fun renameCompartment(compartmentId: Long, name: String) {
        viewModelScope.launch {
            runCatching { repository.renameCompartment(compartmentId, name) }
                .onFailure { errorMessage.value = it.message ?: "Failed to rename box" }
        }
    }

    fun deleteCompartment(compartmentId: Long) {
        viewModelScope.launch {
            runCatching { repository.deleteCompartment(compartmentId) }
                .onFailure { errorMessage.value = it.message ?: "Failed to delete box" }
        }
    }

    fun clearError() {
        errorMessage.value = null
    }
}
