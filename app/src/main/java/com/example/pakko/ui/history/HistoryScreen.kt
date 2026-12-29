package com.example.pakko.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.TrackedPackage
import com.example.pakko.ui.PreviewData
import com.example.pakko.ui.components.CarrierTrackingLine
import com.example.pakko.ui.components.PakkoCard
import com.example.pakko.ui.components.PakkoHeader
import com.example.pakko.ui.components.PillFilterRow
import com.example.pakko.ui.components.ScreenTitle
import com.example.pakko.ui.components.SectionHeader
import com.example.pakko.ui.components.StatusChip
import com.example.pakko.ui.theme.PakkoTheme
import com.example.pakko.ui.util.TimeFormat

@Composable
fun HistoryScreen(
    onPackageClick: (Long) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryContent(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onCarrierChange = viewModel::onCarrierChange,
        onPackageClick = onPackageClick,
    )
}

private val carrierFilters: List<Carrier?> = listOf(null, Carrier.UPS, Carrier.FEDEX, Carrier.USPS, Carrier.DHL)

@Composable
fun HistoryContent(
    uiState: HistoryUiState,
    onQueryChange: (String) -> Unit,
    onCarrierChange: (Carrier?) -> Unit,
    onPackageClick: (Long) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val groups = uiState.packages.groupBy { TimeFormat.monthYear(it.deliveredAt()) }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "title") {
            ScreenTitle("Package history") {
                Text(
                    "${uiState.totalDelivered} delivered",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item(key = "search") {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search package or tracking #") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) { Icon(Icons.Outlined.Close, contentDescription = "Clear search") }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item(key = "filters") {
            PillFilterRow(
                options = carrierFilters,
                selected = uiState.carrier,
                label = { it?.displayName?.uppercase() ?: "All" },
                onSelect = onCarrierChange,
            )
        }
        if (!uiState.isLoading && uiState.packages.isEmpty()) {
            item(key = "empty") {
                Text(
                    if (uiState.totalDelivered == 0) "Delivered packages will show up here." else "No packages match your search.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                )
            }
        }
        groups.forEach { (month, packages) ->
            item(key = "m-$month") { SectionHeader(month) }
            items(packages, key = { it.id }) { pkg -> HistoryCard(pkg, onClick = { onPackageClick(pkg.id) }) }
        }
    }
}

@Composable
private fun HistoryCard(pkg: TrackedPackage, onClick: () -> Unit) {
    PakkoCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                pkg.label,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            StatusChip(pkg.status)
        }
        Spacer(Modifier.height(4.dp))
        CarrierTrackingLine(pkg.carrier, pkg.trackingNumber)
        Spacer(Modifier.height(8.dp))
        val detail = pkg.latestEvent?.detail
        Text(
            listOfNotNull("Delivered ${TimeFormat.shortDate(pkg.deliveredAt())}", detail).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun HistoryPreview() {
    PakkoTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column {
                PakkoHeader(activeCount = 3)
                HistoryContent(
                    uiState = HistoryUiState(PreviewData.delivered, totalDelivered = 4, isLoading = false),
                    onQueryChange = {}, onCarrierChange = {}, onPackageClick = {},
                )
            }
        }
    }
}
