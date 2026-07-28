package com.fridgesystem.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.fridgesystem.data.repository.FridgeRepository
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

object InventorySyncRuntime {
    private const val APP_SYNC_VERSION = "android-app"
    private const val LOCAL_CHANGE_DEBOUNCE_MS = 1_500L
    private const val POLL_INTERVAL_MS = 30_000L
    private const val PERIODIC_FULL_SYNC_MS = 5 * 60_000L
    private const val PERIODIC_WORK_NAME = "inventory_sync_periodic"
    private const val IMMEDIATE_WORK_NAME = "inventory_sync_immediate"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val localChangeSignals = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val client = InventorySyncUploader()
    private val debugState = MutableStateFlow(InventorySyncDebugState())

    @Volatile
    private var initialized = false

    @Volatile
    private var suppressLocalNotifications = false

    private lateinit var appContext: Context
    private lateinit var repository: FridgeRepository

    @OptIn(FlowPreview::class)
    fun initialize(context: Context, repository: FridgeRepository) {
        if (initialized) return
        this.appContext = context.applicationContext
        this.repository = repository
        initialized = true
        schedulePeriodicSync()

        scope.launch {
            localChangeSignals.debounce(LOCAL_CHANGE_DEBOUNCE_MS).collect {
                pushSnapshot()
                scheduleImmediateSync()
            }
        }
        scope.launch {
            while (true) {
                delay(POLL_INTERVAL_MS)
                pollRemoteChanges(repository)
            }
        }
    }

    fun notifyLocalDataChanged() {
        if (!initialized || suppressLocalNotifications) return
        localChangeSignals.tryEmit(Unit)
    }

    fun observeDebugState(): StateFlow<InventorySyncDebugState> = debugState

    suspend fun performSyncPass(repository: FridgeRepository = this.repository) {
        pollRemoteChanges(repository)
    }

    suspend fun pushNow(repository: FridgeRepository = this.repository): InventorySyncActionResult {
        updateDebugState(InventorySyncDebugStatus.RUNNING, "Uploading snapshot...")
        val result = pushSnapshot(repository)
        updateDebugState(result)
        return result
    }

    suspend fun pullNow(repository: FridgeRepository = this.repository): InventorySyncActionResult {
        updateDebugState(InventorySyncDebugStatus.RUNNING, "Pulling remote changes...")
        val result = pollRemoteChanges(repository)
        updateDebugState(result)
        return result
    }

    private suspend fun pollRemoteChanges(repository: FridgeRepository): InventorySyncActionResult {
        val settings = InventorySyncPreferences.observeSettings().value
        if (settings.baseUrl.isBlank()) {
            return InventorySyncActionResult(false, "Remote debug URL is not configured")
        }

        val afterSeq = InventorySyncPreferences.getLastAppliedChangeSeq()
        val pull = runCatching { client.fetchChanges(settings, afterSeq) }.getOrElse {
            return InventorySyncActionResult(false, it.message ?: "Pull failed")
        }
        if (!pull.success) return InventorySyncActionResult(false, pull.message)

        val response = pull.response
            ?: return InventorySyncActionResult(true, "Connected to remote debug endpoint")

        if (response.changes.isNotEmpty()) {
            suppressLocalNotifications = true
            try {
                val maxSeq = repository.applyRemoteChanges(response.changes)
                InventorySyncPreferences.setLastAppliedChangeSeq(maxSeq)
            } finally {
                suppressLocalNotifications = false
            }

            val uploadResult = pushSnapshot(repository)
            return if (uploadResult.success) {
                InventorySyncActionResult(
                    success = true,
                    message = "Applied ${response.changes.size} remote change(s) and uploaded a fresh snapshot"
                )
            } else {
                InventorySyncActionResult(
                    success = false,
                    message = "Applied ${response.changes.size} remote change(s), but snapshot upload failed: ${uploadResult.message}"
                )
            }
        }

        val lastSyncAt = InventorySyncPreferences.getLastSuccessfulSyncAt()
        return if (System.currentTimeMillis() - lastSyncAt >= PERIODIC_FULL_SYNC_MS) {
            pushSnapshot(repository)
        } else {
            InventorySyncActionResult(true, "Remote debug endpoint reachable. No queued changes")
        }
    }

    private suspend fun pushSnapshot(repository: FridgeRepository = this.repository): InventorySyncActionResult {
        val settings = InventorySyncPreferences.observeSettings().value
        if (settings.baseUrl.isBlank()) {
            return InventorySyncActionResult(false, "Remote debug URL is not configured")
        }

        return runCatching {
            val snapshot = repository.buildInventorySyncSnapshot(APP_SYNC_VERSION)
            client.upload(
                settings = settings,
                snapshot = snapshot,
                acknowledgedChangeSeq = InventorySyncPreferences.getLastAppliedChangeSeq()
            )
        }.fold(
            onSuccess = { result ->
                if (result.success) {
                    InventorySyncPreferences.markSuccessfulSync()
                }
                InventorySyncActionResult(result.success, result.message)
            },
            onFailure = {
                InventorySyncActionResult(false, it.message ?: "Upload failed")
            }
        )
    }

    private fun updateDebugState(result: InventorySyncActionResult) {
        updateDebugState(
            status = if (result.success) InventorySyncDebugStatus.SUCCESS else InventorySyncDebugStatus.ERROR,
            message = result.message
        )
    }

    private fun updateDebugState(
        status: InventorySyncDebugStatus,
        message: String
    ) {
        debugState.value = InventorySyncDebugState(
            status = status,
            message = message,
            updatedAt = System.currentTimeMillis()
        )
    }

    private fun schedulePeriodicSync() {
        if (!::appContext.isInitialized) return
        val request = PeriodicWorkRequestBuilder<InventorySyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()
        WorkManager.getInstance(appContext).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    private fun scheduleImmediateSync() {
        if (!::appContext.isInitialized) return
        val request = OneTimeWorkRequestBuilder<InventorySyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()
        WorkManager.getInstance(appContext).enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}

data class InventorySyncActionResult(
    val success: Boolean,
    val message: String
)

data class InventorySyncDebugState(
    val status: InventorySyncDebugStatus = InventorySyncDebugStatus.IDLE,
    val message: String = "",
    val updatedAt: Long = 0L
)

enum class InventorySyncDebugStatus {
    IDLE,
    RUNNING,
    SUCCESS,
    ERROR
}
