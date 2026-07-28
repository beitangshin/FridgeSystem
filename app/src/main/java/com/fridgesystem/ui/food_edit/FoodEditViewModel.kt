package com.fridgesystem.ui.food_edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgesystem.data.model.UnitType
import com.fridgesystem.data.repository.FridgeRepository
import com.fridgesystem.domain.model.Compartment
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FoodEditForm(
    val name: String = "",
    val quantity: String = "",
    val unit: UnitType = UnitType.PIECE,
    val compartmentId: Long? = null,
    val category: String = "",
    val note: String = ""
)

data class FoodEditUiState(
    val fridgeId: Long = 0,
    val foodId: Long? = null,
    val form: FoodEditForm = FoodEditForm(),
    val compartments: List<Compartment> = emptyList(),
    val errorMessage: String? = null,
    val savedFoodId: Long? = null
)

@HiltViewModel
class FoodEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: FridgeRepository
) : ViewModel() {
    private val fridgeId: Long = checkNotNull(savedStateHandle["fridgeId"])
    private val foodIdArg: Long = checkNotNull(savedStateHandle["foodId"])
    private val compartmentIdArg: Long = savedStateHandle["compartmentId"] ?: -1L
    private val form = MutableStateFlow(FoodEditForm())
    private val errorMessage = MutableStateFlow<String?>(null)
    private val savedFoodId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<FoodEditUiState> = combine(
        form,
        repository.observeCompartments(fridgeId),
        errorMessage,
        savedFoodId
    ) { currentForm, compartments, error, savedId ->
        val ensuredCompartmentId = currentForm.compartmentId ?: compartmentIdArg.takeIf { it > 0 } ?: compartments.firstOrNull()?.id
        FoodEditUiState(
            fridgeId = fridgeId,
            foodId = foodIdArg.takeIf { it > 0 },
            form = currentForm.copy(compartmentId = ensuredCompartmentId),
            compartments = compartments,
            errorMessage = error,
            savedFoodId = savedId
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FoodEditUiState(fridgeId = fridgeId))

    init {
        viewModelScope.launch {
            repository.observeCompartments(fridgeId).collect { compartments ->
                if (form.value.compartmentId == null && compartments.isNotEmpty()) {
                    form.value = form.value.copy(compartmentId = compartmentIdArg.takeIf { it > 0 } ?: compartments.first().id)
                }
            }
        }
        if (foodIdArg > 0) {
            viewModelScope.launch {
                repository.observeFoodItem(foodIdArg).collect { food ->
                    food?.let {
                        form.value = FoodEditForm(
                            name = it.name,
                            quantity = it.quantity.toString(),
                            unit = it.unit,
                            compartmentId = it.compartmentId,
                            category = it.category.orEmpty(),
                            note = it.note.orEmpty()
                        )
                    }
                }
            }
        }
    }

    fun updateName(value: String) {
        form.value = form.value.copy(name = value)
    }

    fun updateQuantity(value: String) {
        form.value = form.value.copy(quantity = value)
    }

    fun updateUnit(value: UnitType) {
        form.value = form.value.copy(unit = value)
    }

    fun updateCompartment(value: Long) {
        form.value = form.value.copy(compartmentId = value)
    }

    fun updateCategory(value: String) {
        form.value = form.value.copy(category = value)
    }

    fun updateNote(value: String) {
        form.value = form.value.copy(note = value)
    }

    fun save() {
        viewModelScope.launch {
            val current = form.value
            val selectedCompartmentId = current.compartmentId
            if (selectedCompartmentId == null) {
                errorMessage.value = "Please create a compartment first"
                return@launch
            }
            runCatching {
                repository.upsertFood(
                    fridgeId = fridgeId,
                    foodId = foodIdArg.takeIf { it > 0 },
                    compartmentId = selectedCompartmentId,
                    name = current.name,
                    quantity = current.quantity.toDoubleOrNull() ?: 0.0,
                    unit = current.unit,
                    category = current.category,
                    note = current.note
                )
            }.onSuccess {
                savedFoodId.value = it
            }.onFailure {
                errorMessage.value = it.message ?: "Failed to save food"
            }
        }
    }

    fun clearError() {
        errorMessage.value = null
    }
}
