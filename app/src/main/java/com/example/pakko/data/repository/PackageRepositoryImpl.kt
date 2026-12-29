package com.example.pakko.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.pakko.data.local.AlertDao
import com.example.pakko.data.local.PackageDao
import com.example.pakko.data.local.entity.AlertEntity
import com.example.pakko.data.local.entity.PackageEntity
import com.example.pakko.data.mapper.toDomain
import com.example.pakko.data.mapper.toEntity
import com.example.pakko.data.remote.TrackingService
import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.domain.model.TrackedPackage
import com.example.pakko.domain.model.TrackingEvent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Room is the single source of truth; the tracker only writes into it. */
@Singleton
class PackageRepositoryImpl @Inject constructor(
    private val dao: PackageDao,
    private val alertDao: AlertDao,
    private val trackingService: TrackingService,
) : PackageRepository {

    override fun observePackages(): Flow<List<TrackedPackage>> =
        dao.observePackagesWithEvents().map { list -> list.map { it.toDomain() } }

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
        val previousEventCount = dao.countEvents(id)
        val result = trackingService.track(pkg.trackingNumber, pkg.carrier)
        dao.replaceTracking(
            pkg.copy(
                status = result.status,
                estimatedDelivery = result.estimatedDelivery,
                lastUpdated = System.currentTimeMillis(),
            ),
            result.events.map { it.toEntity(id) },
        )
        // Alert on new updates, but not for the very first lookup right after adding.
        val newest = result.events.maxByOrNull { it.timestamp }
        if (previousEventCount > 0 && result.events.size > previousEventCount && newest != null) {
            alertDao.insert(
                AlertEntity(
                    packageId = id,
                    status = newest.status,
                    title = newest.description,
                    message = alertMessage(pkg.label, newest),
                    timestamp = newest.timestamp,
                ),
            )
        }
    }

    override suspend fun refreshAll() {
        dao.getAllPackages()
            .filterNot { it.status.isFinal }
            .forEach { refresh(it.id) }
    }

    override suspend fun deletePackage(id: Long) = dao.deletePackage(id)

    private fun alertMessage(label: String, event: TrackingEvent): String {
        val where = event.location
        return when (event.status) {
            PackageStatus.DELIVERED ->
                "$label ${event.detail?.replaceFirstChar(Char::lowercase) ?: "was delivered"}."
            PackageStatus.OUT_FOR_DELIVERY ->
                if (where != null) "$label is out for delivery in $where." else "$label is out for delivery."
            PackageStatus.EXCEPTION ->
                listOfNotNull("$label delayed" + (where?.let { " in $it" } ?: "") + ".", event.detail?.let { "$it." })
                    .joinToString(" ")
            PackageStatus.IN_TRANSIT ->
                if (where != null) "$label reached $where." else "$label is in transit."
            PackageStatus.ORDERED -> "$label: ${event.description.replaceFirstChar(Char::lowercase)}."
        }
    }
}
