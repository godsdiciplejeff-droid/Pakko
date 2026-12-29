package com.example.pakko.ui.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pakko.domain.model.Alert
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.ui.PreviewData
import com.example.pakko.ui.components.PakkoCard
import com.example.pakko.ui.components.PakkoHeader
import com.example.pakko.ui.components.PillFilterRow
import com.example.pakko.ui.components.ScreenTitle
import com.example.pakko.ui.components.SectionHeader
import com.example.pakko.ui.components.UnreadDot
import com.example.pakko.ui.theme.PakkoTheme
import com.example.pakko.ui.util.TimeFormat

@Composable
fun AlertsScreen(
    onPackageClick: (Long) -> Unit,
    viewModel: AlertsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AlertsContent(
        uiState = uiState,
        onFilterChange = viewModel::onFilterChange,
        onMarkAllRead = viewModel::onMarkAllRead,
        onAlertClick = { alert ->
            viewModel.onAlertOpened(alert)
            onPackageClick(alert.packageId)
        },
    )
}

@Composable
fun AlertsContent(
    uiState: AlertsUiState,
    onFilterChange: (AlertFilter) -> Unit,
    onMarkAllRead: () -> Unit,
    onAlertClick: (Alert) -> Unit,
) {
    val now = System.currentTimeMillis()
    val groups = uiState.alerts.groupBy { TimeFormat.dayHeader(it.timestamp, now) }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "title") {
            ScreenTitle("Notifications") {
                if (uiState.unreadCount > 0) {
                    TextButton(onClick = onMarkAllRead) {
                        Text("Mark all read", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        item(key = "filters") {
            PillFilterRow(
                options = AlertFilter.entries,
                selected = uiState.filter,
                label = {
                    when (it) {
                        AlertFilter.ALL -> "All"
                        AlertFilter.UNREAD -> if (uiState.unreadCount > 0) "Unread (${uiState.unreadCount})" else "Unread"
                        AlertFilter.OUT_FOR_DELIVERY -> "Out for delivery"
                    }
                },
                onSelect = onFilterChange,
            )
        }
        if (!uiState.isLoading && uiState.alerts.isEmpty()) {
            item(key = "empty") {
                Text(
                    if (uiState.filter == AlertFilter.ALL) "No notifications yet.\nYou'll see tracking updates here." else "Nothing here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                )
            }
        }
        groups.forEach { (header, alerts) ->
            item(key = "h-$header") { SectionHeader(header) }
            items(alerts, key = { it.id }) { alert -> AlertCard(alert, now, onClick = { onAlertClick(alert) }) }
        }
    }
}

@Composable
private fun AlertCard(alert: Alert, now: Long, onClick: () -> Unit) {
    val colors = PakkoTheme.statusColors.forStatus(alert.status)
    PakkoCard(onClick = onClick) {
        Row {
            Box(
                Modifier.size(44.dp).background(colors.container, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(alert.status.icon(), contentDescription = null, tint = colors.content, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(alert.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (TimeFormat.isSameDay(alert.timestamp, now)) TimeFormat.relative(alert.timestamp, now)
                        else TimeFormat.clockOrDate(alert.timestamp, now),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!alert.isRead) {
                        Spacer(Modifier.width(8.dp))
                        UnreadDot()
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(alert.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun PackageStatus.icon(): ImageVector = when (this) {
    PackageStatus.ORDERED -> Icons.Outlined.Inventory2
    PackageStatus.IN_TRANSIT -> Icons.Outlined.Hub
    PackageStatus.OUT_FOR_DELIVERY -> Icons.Outlined.LocalShipping
    PackageStatus.DELIVERED -> Icons.Outlined.CheckCircle
    PackageStatus.EXCEPTION -> Icons.Outlined.Schedule
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun AlertsPreview() {
    PakkoTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column {
                PakkoHeader(activeCount = 3)
                AlertsContent(
                    uiState = AlertsUiState(PreviewData.alerts, unreadCount = 3, isLoading = false),
                    onFilterChange = {}, onMarkAllRead = {}, onAlertClick = {},
                )
            }
        }
    }
}
