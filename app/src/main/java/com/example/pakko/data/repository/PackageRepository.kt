package com.example.pakko.data.repository

import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.TrackedPackage
import kotlinx.coroutines.flow.Flow

interface PackageRepository {
    fun observePackages(): Flow<List<TrackedPackage>>
    fun observePackage(id: Long): Flow<TrackedPackage?>

    /** Saves a new package, fetches its initial tracking, and returns its id. */
    suspend fun addPackage(trackingNumber: String, carrier: Carrier, label: String): Long
    suspend fun refresh(id: Long)
    suspend fun refreshAll()
    suspend fun deletePackage(id: Long)
}
