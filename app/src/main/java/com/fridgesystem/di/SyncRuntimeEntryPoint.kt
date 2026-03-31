package com.fridgesystem.di

import com.fridgesystem.data.repository.FridgeRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SyncRuntimeEntryPoint {
    fun fridgeRepository(): FridgeRepository
}
