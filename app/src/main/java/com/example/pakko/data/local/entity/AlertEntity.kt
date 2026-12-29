package com.example.pakko.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.pakko.domain.model.PackageStatus

@Entity(
    tableName = "alerts",
    foreignKeys = [
        ForeignKey(
            entity = PackageEntity::class,
            parentColumns = ["id"],
            childColumns = ["packageId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("packageId")],
)
data class AlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageId: Long,
    val status: PackageStatus,
    val title: String,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean = false,
)
