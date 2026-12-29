package com.example.pakko.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.pakko.data.local.entity.PackageEntity
import com.example.pakko.data.local.entity.TrackingEventEntity

@Database(
    entities = [PackageEntity::class, TrackingEventEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class PakkoDatabase : RoomDatabase() {
    abstract fun packageDao(): PackageDao

    companion object {
        const val NAME = "pakko.db"
    }
}
