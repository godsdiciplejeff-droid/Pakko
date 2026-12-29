package com.example.pakko.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.pakko.data.local.PackageDao
import com.example.pakko.data.local.entity.PackageEntity
import com.example.pakko.data.mapper.toDomain
import com.example.pakko.data.mapper.toEntity
import com.example.pakko.data.remote.TrackingService
import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.domain.model.TrackedPackage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Room is the single source of truth; the tracker only writes into it. */
@Singleton
class PackageRepositoryImpl @Inject constructor(
    private val dao: PackageDao,
    private val trackingService: TrackingService,
) : PackageRepository {

    override fun observePackages(): Flow<List<TrackedPackage>> =
        dao.observePackages().map { list -> list.map { it.toDomain() } }

    override fun observePackage(id: Long): Flow<TrackedPackage?> =
        dao.observePackageWithEvents(id).map { it?.toDomain() }

    override suspend fun addPackage(trackingNumber: String, carrier: Carrier, label: String): Long {
        val now = System.currentTimeMillis()
        val id = try {
            dao.insertPackage(
                PackageEntity(
                    trackingNumber = trackingNumber,
                    carrier = carrier,
                    label = label,
                    status = PackageStatus.ORDERED,
                    createdAt = now,
                    lastUpdated = now,
                ),
            )
        } catch (_: SQLiteConstraintException) {
            throw DuplicatePackageException(trackingNumber)
        }
        // The package is saved even if the first lookup fails; the user can pull to refresh later.
        try {
            refresh(id)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
        return id
    }

    override suspend fun refresh(id: Long) {
        val pkg = dao.getPackage(id) ?: return
        val result = trackingService.track(pkg.trackingNumber, pkg.carrier)
        dao.replaceTracking(
            pkg.copy(status = result.status, lastUpdated = System.currentTimeMillis()),
            result.events.map { it.toEntity(id) },
        )
    }

    override suspend fun refreshAll() {
        dao.getAllPackages()
            .filterNot { it.status.isFinal }
            .forEach { refresh(it.id) }
    }

    override suspend fun deletePackage(id: Long) = dao.deletePackage(id)
}
