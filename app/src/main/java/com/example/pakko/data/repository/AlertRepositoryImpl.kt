package com.example.pakko.data.repository

import com.example.pakko.data.local.AlertDao
import com.example.pakko.data.mapper.toDomain
import com.example.pakko.domain.model.Alert
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertRepositoryImpl @Inject constructor(
    private val dao: AlertDao,
) : AlertRepository {
    override fun observeAlerts(): Flow<List<Alert>> = dao.observeAlerts().map { list -> list.map { it.toDomain() } }
    override fun observeUnreadCount(): Flow<Int> = dao.observeUnreadCount()
    override suspend fun markRead(id: Long) = dao.markRead(id)
    override suspend fun markAllRead() = dao.markAllRead()
}
