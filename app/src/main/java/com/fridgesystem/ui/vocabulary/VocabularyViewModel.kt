package com.fridgesystem.ui.vocabulary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgesystem.data.repository.FridgeRepository
import com.fridgesystem.domain.model.VocabularyEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class VocabularyUiState(
    val entries: List<VocabularyEntry> = emptyList()
)

@HiltViewModel
class VocabularyViewModel @Inject constructor(
    repository: FridgeRepository
) : ViewModel() {
    val uiState: StateFlow<VocabularyUiState> = repository.observeVocabulary()
        .map { VocabularyUiState(entries = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VocabularyUiState())
}
