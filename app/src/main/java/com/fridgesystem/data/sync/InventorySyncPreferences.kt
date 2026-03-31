package com.fridgesystem.data.sync

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object InventorySyncPreferences {
    private const val PREFS_NAME = "inventory_sync_prefs"
    private const val KEY_BASE_URL = "base_url"
    private const val KEY_TOKEN = "token"
    private const val KEY_LAST_APPLIED_CHANGE_SEQ = "last_applied_change_seq"
    private const val KEY_LAST_SUCCESSFUL_SYNC_AT = "last_successful_sync_at"

    private lateinit var preferences: SharedPreferences
    private val settingsFlow = MutableStateFlow(InventorySyncSettings())
    private val stateFlow = MutableStateFlow(InventorySyncPreferenceState())

    fun initialize(context: Context) {
        if (::preferences.isInitialized) return
        preferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        publishState()
    }

    fun observeSettings(): StateFlow<InventorySyncSettings> = settingsFlow

    fun observeState(): StateFlow<InventorySyncPreferenceState> = stateFlow

    fun save(baseUrl: String, token: String) {
        val normalized = InventorySyncSettings(
            baseUrl = baseUrl.trim().removeSuffix("/"),
            token = token.trim()
        )
        if (::preferences.isInitialized) {
            preferences.edit()
                .putString(KEY_BASE_URL, normalized.baseUrl)
                .putString(KEY_TOKEN, normalized.token)
                .apply()
        }
        publishState(
            settings = normalized,
            lastAppliedChangeSeq = getLastAppliedChangeSeq(),
            lastSuccessfulSyncAt = getLastSuccessfulSyncAt()
        )
    }

    fun getLastAppliedChangeSeq(): Long =
        if (::preferences.isInitialized) preferences.getLong(KEY_LAST_APPLIED_CHANGE_SEQ, 0L) else 0L

    fun setLastAppliedChangeSeq(value: Long) {
        if (::preferences.isInitialized) {
            preferences.edit().putLong(KEY_LAST_APPLIED_CHANGE_SEQ, value).apply()
        }
        publishState(
            settings = settingsFlow.value,
            lastAppliedChangeSeq = value,
            lastSuccessfulSyncAt = getLastSuccessfulSyncAt()
        )
    }

    fun getLastSuccessfulSyncAt(): Long =
        if (::preferences.isInitialized) preferences.getLong(KEY_LAST_SUCCESSFUL_SYNC_AT, 0L) else 0L

    fun markSuccessfulSync(timestamp: Long = System.currentTimeMillis()) {
        if (::preferences.isInitialized) {
            preferences.edit().putLong(KEY_LAST_SUCCESSFUL_SYNC_AT, timestamp).apply()
        }
        publishState(
            settings = settingsFlow.value,
            lastAppliedChangeSeq = getLastAppliedChangeSeq(),
            lastSuccessfulSyncAt = timestamp
        )
    }

    private fun publishState(
        settings: InventorySyncSettings = currentSettings(),
        lastAppliedChangeSeq: Long = if (::preferences.isInitialized) {
            preferences.getLong(KEY_LAST_APPLIED_CHANGE_SEQ, 0L)
        } else {
            0L
        },
        lastSuccessfulSyncAt: Long = if (::preferences.isInitialized) {
            preferences.getLong(KEY_LAST_SUCCESSFUL_SYNC_AT, 0L)
        } else {
            0L
        }
    ) {
        settingsFlow.value = settings
        stateFlow.value = InventorySyncPreferenceState(
            baseUrl = settings.baseUrl,
            token = settings.token,
            lastAppliedChangeSeq = lastAppliedChangeSeq,
            lastSuccessfulSyncAt = lastSuccessfulSyncAt
        )
    }

    private fun currentSettings(): InventorySyncSettings =
        if (::preferences.isInitialized) {
            InventorySyncSettings(
                baseUrl = preferences.getString(KEY_BASE_URL, "").orEmpty(),
                token = preferences.getString(KEY_TOKEN, "").orEmpty()
            )
        } else {
            InventorySyncSettings()
        }
}

data class InventorySyncPreferenceState(
    val baseUrl: String = "",
    val token: String = "",
    val lastAppliedChangeSeq: Long = 0L,
    val lastSuccessfulSyncAt: Long = 0L
)
