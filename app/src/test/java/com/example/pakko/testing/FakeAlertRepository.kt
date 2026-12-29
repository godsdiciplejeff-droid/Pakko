package com.example.pakko.testing

import com.example.pakko.data.repository.AlertRepository
import com.example.pakko.domain.model.Alert
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeAlertRepository(initial: List<Alert> = emptyList()) : AlertRepository {
    private val alerts = MutableStateFlow(initial)

    override fun observeAlerts(): Flow<List<Alert>> = alerts
    override fun observeUnreadCount(): Flow<Int> = alerts.map { list -> list.count { !it.isRead } }
    override suspend fun markRead(id: Long) = alerts.update { list -> list.map { if (it.id == id) it.copy(isRead = true) else it } }
    override suspend fun markAllRead() = alerts.update { list -> list.map { it.copy(isRead = true) } }
}
