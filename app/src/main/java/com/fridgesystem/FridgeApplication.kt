package com.fridgesystem

import android.app.Application
import dagger.hilt.android.EntryPointAccessors
import com.fridgesystem.data.sync.InventorySyncPreferences
import com.fridgesystem.data.sync.InventorySyncRuntime
import com.fridgesystem.di.SyncRuntimeEntryPoint
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class FridgeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        InventorySyncPreferences.initialize(this)
        val entryPoint = EntryPointAccessors.fromApplication(this, SyncRuntimeEntryPoint::class.java)
        InventorySyncRuntime.initialize(this, entryPoint.fridgeRepository())
    }
}
