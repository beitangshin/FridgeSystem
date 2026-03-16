package com.fridgesystem.di

import android.content.Context
import androidx.room.Room
import com.fridgesystem.data.local.AppDatabase
import com.fridgesystem.domain.usecase.TimeRangeFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "fridge-system.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideTimeRangeFactory(): TimeRangeFactory = TimeRangeFactory()
}
