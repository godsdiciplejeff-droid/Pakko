package com.example.pakko.di

import android.content.Context
import androidx.room.Room
import com.example.pakko.data.local.AlertDao
import com.example.pakko.data.local.PackageDao
import com.example.pakko.data.local.PakkoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PakkoDatabase =
        Room.databaseBuilder(context, PakkoDatabase::class.java, PakkoDatabase.NAME)
            // Pre-release: wipe local data on schema changes. Add real migrations before shipping.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun providePackageDao(db: PakkoDatabase): PackageDao = db.packageDao()

    @Provides
    fun provideAlertDao(db: PakkoDatabase): AlertDao = db.alertDao()
}
