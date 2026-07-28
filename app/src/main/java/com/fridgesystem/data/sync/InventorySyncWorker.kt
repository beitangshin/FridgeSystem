package com.fridgesystem.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fridgesystem.di.SyncRuntimeEntryPoint
import dagger.hilt.android.EntryPointAccessors

class InventorySyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        InventorySyncPreferences.initialize(applicationContext)
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            SyncRuntimeEntryPoint::class.java
        )
        return runCatching {
            InventorySyncRuntime.performSyncPass(entryPoint.fridgeRepository())
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}
