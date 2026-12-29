package com.example.pakko.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.pakko.data.local.entity.PackageEntity
import com.example.pakko.data.local.entity.PackageWithEvents
import com.example.pakko.data.local.entity.TrackingEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PackageDao {

    @Transaction
    @Query("SELECT * FROM packages ORDER BY lastUpdated DESC")
    fun observePackagesWithEvents(): Flow<List<PackageWithEvents>>

    @Transaction
    @Query("SELECT * FROM packages WHERE id = :id")
    fun observePackageWithEvents(id: Long): Flow<PackageWithEvents?>

    @Query("SELECT * FROM packages WHERE id = :id")
    suspend fun getPackage(id: Long): PackageEntity?

    @Query("SELECT * FROM packages")
    suspend fun getAllPackages(): List<PackageEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPackage(pkg: PackageEntity): Long

    @Update
    suspend fun updatePackage(pkg: PackageEntity)

    @Query("DELETE FROM packages WHERE id = :id")
    suspend fun deletePackage(id: Long)

    @Insert
    suspend fun insertEvents(events: List<TrackingEventEntity>)

    @Query("DELETE FROM tracking_events WHERE packageId = :packageId")
    suspend fun deleteEventsFor(packageId: Long)

    @Query("SELECT COUNT(*) FROM tracking_events WHERE packageId = :packageId")
    suspend fun countEvents(packageId: Long): Int

    /** Replaces a package's status and its full event history atomically. */
    @Transaction
    suspend fun replaceTracking(pkg: PackageEntity, events: List<TrackingEventEntity>) {
        updatePackage(pkg)
        deleteEventsFor(pkg.id)
        insertEvents(events)
    }
}
