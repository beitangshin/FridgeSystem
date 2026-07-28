package com.fridgesystem.ui.fridge_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgesystem.data.repository.FridgeRepository
import com.fridgesystem.domain.model.FoodSearchResult
import com.fridgesystem.domain.model.Fridge
import com.fridgesystem.domain.model.VocabularyEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FridgeListUiState(
    val fridges: List<Fridge> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<FoodSearchResult> = emptyList(),
    val vocabularyPreview: List<VocabularyEntry> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class FridgeListViewModel @Inject constructor(
    private val repository: FridgeRepository
) : ViewModel() {
    private val errorMessage = MutableStateFlow<String?>(null)
    private val searchQuery = MutableStateFlow("")

    private data class FridgeListBaseState(
        val fridges: List<Fridge>,
        val query: String,
        val searchResults: List<FoodSearchResult>,
        val vocabularyPreview: List<VocabularyEntry>
    )

    val uiState: StateFlow<FridgeListUiState> = combine(
        combine(
            repository.observeFridges(),
            searchQuery,
            searchQuery.flatMapLatest { repository.observeGlobalFoodSearch(it) },
            repository.observeVocabulary()
        ) { fridges, query, searchResults, vocabulary ->
            FridgeListBaseState(
                fridges = fridges,
                query = query,
                searchResults = if (query.isBlank()) emptyList() else searchResults,
                vocabularyPreview = vocabulary.take(8)
            )
        },
        errorMessage
    ) { base, message ->
        FridgeListUiState(
            fridges = base.fridges,
            searchQuery = base.query,
            searchResults = base.searchResults,
            vocabularyPreview = base.vocabularyPreview,
            errorMessage = message
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FridgeListUiState())

    fun updateSearchQuery(value: String) {
        searchQuery.value = value
    }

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
            runCatching { block() }.onFailure { errorMessage.value = it.message ?: "Operation failed" }
        }
    }
}
