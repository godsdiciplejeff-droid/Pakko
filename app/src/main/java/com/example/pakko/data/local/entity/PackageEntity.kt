package com.example.pakko.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.PackageStatus

@Entity(
    tableName = "packages",
    indices = [Index(value = ["trackingNumber"], unique = true)],
)
data class PackageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackingNumber: String,
    val carrier: Carrier,
    val label: String,
    val status: PackageStatus,
    val createdAt: Long,
    val lastUpdated: Long,
    val estimatedDelivery: Long? = null,
)
