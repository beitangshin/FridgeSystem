package com.fridgesystem.ui.food_edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgesystem.data.model.UnitType
import com.fridgesystem.data.repository.FridgeRepository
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
    val category: String = "",
    val note: String = ""
)

data class FoodEditUiState(
    val fridgeId: Long = 0,
    val foodId: Long? = null,
    val form: FoodEditForm = FoodEditForm(),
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
    private val form = MutableStateFlow(FoodEditForm())
    private val errorMessage = MutableStateFlow<String?>(null)
    private val savedFoodId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<FoodEditUiState> = combine(form, errorMessage, savedFoodId) { currentForm, error, savedId ->
        FoodEditUiState(
            fridgeId = fridgeId,
            foodId = foodIdArg.takeIf { it > 0 },
            form = currentForm,
            errorMessage = error,
            savedFoodId = savedId
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FoodEditUiState(fridgeId = fridgeId))

    init {
        if (foodIdArg > 0) {
            viewModelScope.launch {
                repository.observeFoodItem(foodIdArg).collect { food ->
                    food?.let {
                        form.value = FoodEditForm(
                            name = it.name,
                            quantity = it.quantity.toString(),
                            unit = it.unit,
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

    fun updateCategory(value: String) {
        form.value = form.value.copy(category = value)
    }

    fun updateNote(value: String) {
        form.value = form.value.copy(note = value)
    }

    fun save() {
        viewModelScope.launch {
            val current = form.value
            runCatching {
                repository.upsertFood(
                    fridgeId = fridgeId,
                    foodId = foodIdArg.takeIf { it > 0 },
                    name = current.name,
                    quantity = current.quantity.toDoubleOrNull() ?: 0.0,
                    unit = current.unit,
                    category = current.category,
                    note = current.note
                )
            }.onSuccess {
                savedFoodId.value = it
            }.onFailure {
                errorMessage.value = it.message ?: "保存失败"
            }
        }
    }

    fun clearError() {
        errorMessage.value = null
    }
}
