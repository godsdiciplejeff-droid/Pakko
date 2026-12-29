package com.example.pakko.di

import com.example.pakko.data.remote.FakeTrackingService
import com.example.pakko.data.remote.TrackingService
import com.example.pakko.data.repository.AlertRepository
import com.example.pakko.data.repository.AlertRepositoryImpl
import com.example.pakko.data.repository.PackageRepository
import com.example.pakko.data.repository.PackageRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindPackageRepository(impl: PackageRepositoryImpl): PackageRepository

    @Binds
    abstract fun bindAlertRepository(impl: AlertRepositoryImpl): AlertRepository

    /** Replace with a real implementation once a carrier API is integrated. */
    @Binds
    abstract fun bindTrackingService(impl: FakeTrackingService): TrackingService
}
