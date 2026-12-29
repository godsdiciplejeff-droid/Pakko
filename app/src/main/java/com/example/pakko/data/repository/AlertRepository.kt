package com.example.pakko.data.repository

import com.example.pakko.domain.model.Alert
import kotlinx.coroutines.flow.Flow

interface AlertRepository {
    fun observeAlerts(): Flow<List<Alert>>
    fun observeUnreadCount(): Flow<Int>
    suspend fun markRead(id: Long)
    suspend fun markAllRead()
}
