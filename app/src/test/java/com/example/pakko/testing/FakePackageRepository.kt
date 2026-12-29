package com.example.pakko.testing

import com.example.pakko.data.repository.DuplicatePackageException
import com.example.pakko.data.repository.PackageRepository
import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.domain.model.TrackedPackage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakePackageRepository : PackageRepository {

    private val packages = MutableStateFlow<List<TrackedPackage>>(emptyList())
    private var nextId = 1L
    var refreshAllCalls = 0
        private set
    var refreshError: Exception? = null

    override fun observePackages(): Flow<List<TrackedPackage>> = packages

    override fun observePackage(id: Long): Flow<TrackedPackage?> =
        packages.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun addPackage(trackingNumber: String, carrier: Carrier, label: String): Long {
        if (packages.value.any { it.trackingNumber == trackingNumber }) {
            throw DuplicatePackageException(trackingNumber)
        }
        val id = nextId++
        packages.update {
            it + TrackedPackage(id, trackingNumber, carrier, label, PackageStatus.ORDERED, 0L, 0L)
        }
        return id
    }

    override suspend fun refresh(id: Long) {
        refreshError?.let { throw it }
    }

    override suspend fun refreshAll() {
        refreshAllCalls++
        refreshError?.let { throw it }
    }

    override suspend fun deletePackage(id: Long) = packages.update { list -> list.filterNot { it.id == id } }
}
