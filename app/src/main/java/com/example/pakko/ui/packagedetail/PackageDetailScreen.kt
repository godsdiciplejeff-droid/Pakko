package com.example.pakko.ui.packagedetail

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.domain.model.TrackedPackage
import com.example.pakko.domain.model.TrackingEvent
import com.example.pakko.ui.PreviewData
import com.example.pakko.ui.components.PakkoCard
import com.example.pakko.ui.components.StatusChip
import com.example.pakko.ui.theme.MonoText
import com.example.pakko.ui.theme.PakkoTheme
import com.example.pakko.ui.util.TimeFormat
import kotlinx.coroutines.launch

@Composable
fun PackageDetailScreen(
    onBack: () -> Unit,
    viewModel: PackageDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PackageDetailContent(
        uiState = uiState,
        onBack = onBack,
        onRefresh = viewModel::onRefresh,
        onDelete = { viewModel.onDelete(onDeleted = onBack) },
        onErrorShown = viewModel::onErrorShown,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageDetailContent(
    uiState: PackageDetailUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onDelete: () -> Unit,
    onErrorShown: () -> Unit,
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val pkg = (uiState as? PackageDetailUiState.Success)?.pkg

    val error = (uiState as? PackageDetailUiState.Success)?.errorMessage
    LaunchedEffect(error) {
        if (error != null) {
            snackbarHostState.showSnackbar(error)
            onErrorShown()
        }
    }
    val copyTrackingNumber: () -> Unit = {
        pkg?.let {
            scope.launch {
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Tracking number", it.trackingNumber)))
                snackbarHostState.showSnackbar("Tracking number copied")
            }
        }
    }

    Scaffold(
        topBar = { DetailTopBar(title = pkg?.label ?: "Package", onBack = onBack, onCopy = copyTrackingNumber.takeIf { pkg != null }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        val contentModifier = Modifier.fillMaxSize().padding(innerPadding)
        when (uiState) {
            PackageDetailUiState.Loading -> Box(contentModifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            PackageDetailUiState.NotFound -> Box(contentModifier, contentAlignment = Alignment.Center) {
                Text("Package not found", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            is PackageDetailUiState.Success -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = contentModifier,
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item(key = "hero") { HeroCard(uiState.pkg, onCopy = copyTrackingNumber) }
                    item(key = "updates") { TrackingUpdatesCard(uiState.pkg.events) }
                    item(key = "delete") {
                        TextButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Stop tracking this package", color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Stop tracking?") },
            text = { Text("This package and its alerts will be removed from Pakko.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete()
                }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun DetailTopBar(title: String, onBack: () -> Unit, onCopy: (() -> Unit)?) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.statusBarsPadding()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                SquareIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack)
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                )
                if (onCopy != null) {
                    SquareIconButton(Icons.Outlined.ContentCopy, "Copy tracking number", onCopy)
                } else {
                    Spacer(Modifier.size(44.dp))
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun SquareIconButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun HeroCard(pkg: TrackedPackage, onCopy: () -> Unit) {
    PakkoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusChip(pkg.status)
            Spacer(Modifier.weight(1f))
            Text(pkg.carrier.displayName, style = MonoText.small, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(20.dp))
        val (line1, line2) = heroHeadline(pkg)
        Text(line1, style = MaterialTheme.typography.headlineLarge)
        line2?.let { Text(it, style = MaterialTheme.typography.headlineLarge) }
        heroSubtitle(pkg)?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(20.dp))
        JourneyProgress(pkg.status)
        Spacer(Modifier.height(16.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                .clickable(onClickLabel = "Copy tracking number", onClick = onCopy)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(pkg.trackingNumber, style = MonoText.medium, modifier = Modifier.weight(1f))
            Text("Tap to copy", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun heroHeadline(pkg: TrackedPackage): Pair<String, String?> {
    val eta = pkg.estimatedDelivery
    return when {
        pkg.status == PackageStatus.DELIVERED ->
            "Delivered" to (pkg.latestEvent?.timestamp ?: pkg.lastUpdated).let { "${TimeFormat.shortDate(it)}, ${TimeFormat.time(it)}" }
        eta != null -> TimeFormat.etaHeadline(eta)
        else -> pkg.status.displayName to null
    }
}

private fun heroSubtitle(pkg: TrackedPackage): String? {
    val latest = pkg.latestEvent ?: return null
    val where = latest.location?.let { " in $it" } ?: ""
    return "${latest.description}$where." + (latest.detail?.let { " $it." } ?: "")
}

private val journeyLabels = listOf("Ordered", "Shipped", "Out now", "Delivered")

@Composable
private fun JourneyProgress(status: PackageStatus) {
    val current = status.journeyStep
    val accent = if (status == PackageStatus.EXCEPTION) {
        PakkoTheme.statusColors.delayed.accent
    } else {
        MaterialTheme.colorScheme.tertiary
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        journeyLabels.forEachIndexed { index, label ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(if (index <= current) accent else MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = when {
                        index == current -> accent
                        index < current -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun TrackingUpdatesCard(events: List<TrackingEvent>) {
    PakkoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Tracking updates", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Text(
                "${events.size} ${if (events.size == 1) "event" else "events"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(8.dp))
        if (events.isEmpty()) {
            Text(
                "No updates yet. Pull down to refresh.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        }
        events.forEachIndexed { index, event -> TimelineRow(event, index) }
    }
}

@Composable
private fun TimelineRow(event: TrackingEvent, index: Int) {
    val now = System.currentTimeMillis()
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Box(Modifier.width(24.dp).padding(top = 4.dp), contentAlignment = Alignment.TopStart) {
            when (index) {
                0 -> Box(
                    Modifier
                        .size(16.dp)
                        .border(3.dp, MaterialTheme.colorScheme.primaryContainer, CircleShape)
                        .padding(2.dp)
                        .background(MaterialTheme.colorScheme.tertiary, CircleShape),
                )
                1 -> Box(Modifier.padding(2.dp).size(12.dp).background(MaterialTheme.colorScheme.onSurface, CircleShape))
                else -> Box(Modifier.padding(2.dp).size(12.dp).background(MaterialTheme.colorScheme.outline, CircleShape))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(event.description, style = MaterialTheme.typography.titleSmall)
            val datePrefix = if (TimeFormat.isSameDay(event.timestamp, now)) null else TimeFormat.shortDate(event.timestamp)
            val subtitle = listOfNotNull(datePrefix, event.location, event.detail).joinToString(" · ")
            if (subtitle.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(TimeFormat.time(event.timestamp), style = MonoText.small, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun PackageDetailPreview() {
    PakkoTheme {
        PackageDetailContent(PackageDetailUiState.Success(PreviewData.sony), {}, {}, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 1100, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PackageDetailDarkPreview() = PackageDetailPreview()
