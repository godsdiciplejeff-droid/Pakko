package com.example.pakko.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class PackageWithEvents(
    @Embedded val pkg: PackageEntity,
    @Relation(parentColumn = "id", entityColumn = "packageId")
    val events: List<TrackingEventEntity>,
)
