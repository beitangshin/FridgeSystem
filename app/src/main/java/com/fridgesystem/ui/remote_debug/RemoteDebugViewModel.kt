package com.fridgesystem.ui.remote_debug

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgesystem.data.repository.FridgeRepository
import com.fridgesystem.data.sync.InventorySyncDebugState
import com.fridgesystem.data.sync.InventorySyncPreferences
import com.fridgesystem.data.sync.InventorySyncRuntime
import com.fridgesystem.data.sync.InventorySyncUploader
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RemoteDebugUiState(
    val baseUrl: String = "",
    val token: String = "",
    val lastAppliedChangeSeq: Long = 0L,
    val lastSuccessfulSyncAt: Long = 0L,
    val debugState: InventorySyncDebugState = InventorySyncDebugState(),
    val isWorking: Boolean = false,
    val message: String? = null
)

data class RemoteDebugDraftState(
    val baseUrl: String = "",
    val token: String = "",
    val initialized: Boolean = false
)

@HiltViewModel
class RemoteDebugViewModel @Inject constructor(
    private val repository: FridgeRepository,
    private val uploader: InventorySyncUploader
) : ViewModel() {
    private val draftState = MutableStateFlow(RemoteDebugDraftState())
    private val isWorking = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<RemoteDebugUiState> = combine(
        InventorySyncPreferences.observeState(),
        InventorySyncRuntime.observeDebugState(),
        draftState,
        isWorking,
        message
    ) { prefs, debugState, draft, working, message ->
        val baseUrl = if (draft.initialized) draft.baseUrl else prefs.baseUrl
        val token = if (draft.initialized) draft.token else prefs.token
        RemoteDebugUiState(
            baseUrl = baseUrl,
            token = token,
            lastAppliedChangeSeq = prefs.lastAppliedChangeSeq,
            lastSuccessfulSyncAt = prefs.lastSuccessfulSyncAt,
            debugState = debugState,
            isWorking = working,
            message = message
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RemoteDebugUiState())

    fun updateBaseUrl(value: String) {
        draftState.update {
            val base = if (it.initialized) it else it.copy(
                baseUrl = uiState.value.baseUrl,
                token = uiState.value.token,
                initialized = true
            )
            base.copy(baseUrl = value, initialized = true)
        }
    }

    fun updateToken(value: String) {
        draftState.update {
            val base = if (it.initialized) it else it.copy(
                baseUrl = uiState.value.baseUrl,
                token = uiState.value.token,
                initialized = true
            )
            base.copy(token = value, initialized = true)
        }
    }

    fun saveSettings() {
        val current = uiState.value
        InventorySyncPreferences.save(current.baseUrl, current.token)
        message.value = "Remote debug settings saved"
    }

    fun testConnection() {
        launchSyncAction {
            val settings = saveDraftIfNeeded()
            require(settings.baseUrl.isNotBlank()) { "Remote debug URL is required" }
            val result = uploader.fetchChanges(
                settings = settings,
                afterSeq = InventorySyncPreferences.getLastAppliedChangeSeq()
            )
            require(result.success) { result.message }
            "Connected successfully. Pending remote changes: ${result.response?.changes?.size ?: 0}"
        }
    }

    fun uploadNow() {
        launchSyncAction {
            saveDraftIfNeeded()
            InventorySyncRuntime.pushNow(repository).message
        }
    }

    fun pullNow() {
        launchSyncAction {
            saveDraftIfNeeded()
            InventorySyncRuntime.pullNow(repository).message
        }
    }

    fun clearMessage() {
        message.value = null
    }

    private fun launchSyncAction(block: suspend () -> String) {
        viewModelScope.launch {
            isWorking.value = true
            runCatching { block() }
                .onSuccess { message.value = it }
                .onFailure { message.value = it.message ?: "Remote debug action failed" }
            isWorking.value = false
        }
    }

    private fun saveDraftIfNeeded() = InventorySyncPreferences.observeState().value.let { prefs ->
        val draft = draftState.value
        val normalizedBaseUrl = draft.baseUrl.trim().removeSuffix("/")
        val normalizedToken = draft.token.trim()
        if (!draft.initialized || (normalizedBaseUrl == prefs.baseUrl && normalizedToken == prefs.token)) {
            InventorySyncPreferences.observeSettings().value
        } else {
            InventorySyncPreferences.save(normalizedBaseUrl, normalizedToken)
            InventorySyncPreferences.observeSettings().value
        }
    }
}
