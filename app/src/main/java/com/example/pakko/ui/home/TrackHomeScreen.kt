package com.example.pakko.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pakko.ui.PreviewData
import com.example.pakko.ui.components.PakkoCard
import com.example.pakko.ui.components.PakkoHeader
import com.example.pakko.ui.components.ShipmentCard
import com.example.pakko.ui.theme.MonoText
import com.example.pakko.ui.theme.PakkoTheme

@Composable
fun TrackHomeScreen(
    onPackageClick: (Long) -> Unit,
    viewModel: TrackHomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.openPackageId) {
        uiState.openPackageId?.let {
            onPackageClick(it)
            viewModel.onPackageOpened()
        }
    }
    TrackHomeContent(
        uiState = uiState,
        onTrackingNumberChange = viewModel::onTrackingNumberChange,
        onTrack = viewModel::onTrack,
        onScanClick = viewModel::onScanClick,
        onRefresh = viewModel::onRefresh,
        onPackageClick = onPackageClick,
        onMessageShown = viewModel::onMessageShown,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackHomeContent(
    uiState: TrackHomeUiState,
    onTrackingNumberChange: (String) -> Unit,
    onTrack: () -> Unit,
    onScanClick: () -> Unit,
    onRefresh: () -> Unit,
    onPackageClick: (Long) -> Unit,
    onMessageShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            onMessageShown()
        }
    }

    Box(Modifier.fillMaxSize()) {
        PullToRefreshBox(isRefreshing = uiState.isRefreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "track") {
                    TrackPackageCard(uiState.form, onTrackingNumberChange, onTrack, onScanClick)
                }
                item(key = "header") {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.padding(top = 20.dp, bottom = 4.dp),
                    ) {
                        Text("Active shipments", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        Text("Live updates", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (!uiState.isLoading && uiState.activeShipments.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            "No active shipments.\nEnter a tracking number above to get started.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        )
                    }
                }
                items(uiState.activeShipments, key = { it.id }) { pkg ->
                    ShipmentCard(pkg, onClick = { onPackageClick(pkg.id) })
                }
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun TrackPackageCard(
    form: TrackFormState,
    onTrackingNumberChange: (String) -> Unit,
    onTrack: () -> Unit,
    onScanClick: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val fieldShape = RoundedCornerShape(14.dp)
    PakkoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Track a package", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Text("Auto-detects carrier", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = form.trackingNumber,
                onValueChange = onTrackingNumberChange,
                placeholder = { Text("Enter tracking number") },
                leadingIcon = { Icon(Icons.Outlined.Inventory2, contentDescription = null) },
                textStyle = MonoText.medium,
                singleLine = true,
                isError = form.error != null,
                shape = fieldShape,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                ),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = {
                    focusManager.clearFocus()
                    onTrack()
                }),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(10.dp))
            Surface(
                onClick = onScanClick,
                shape = fieldShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.QrCodeScanner, contentDescription = "Scan barcode")
                }
            }
        }
        FieldSupportLine(form)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                focusManager.clearFocus()
                onTrack()
            },
            enabled = !form.isTracking,
            shape = fieldShape,
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            if (form.isTracking) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Text("Track package")
            }
        }
    }
}

@Composable
private fun FieldSupportLine(form: TrackFormState) {
    val (text, color) = when {
        form.error != null -> form.error to MaterialTheme.colorScheme.error
        form.detectedCarrier != null -> "Detected ${form.detectedCarrier.displayName}" to MaterialTheme.colorScheme.onSurfaceVariant
        else -> return
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp, top = 8.dp)) {
        if (form.error == null) {
            Icon(
                Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = PakkoTheme.statusColors.delivered.content,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.bodySmall, color = color)
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun TrackHomePreview() {
    PakkoTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            androidx.compose.foundation.layout.Column {
                PakkoHeader(activeCount = 3)
                TrackHomeContent(
                    uiState = TrackHomeUiState(activeShipments = PreviewData.active, isLoading = false),
                    onTrackingNumberChange = {}, onTrack = {}, onScanClick = {}, onRefresh = {}, onPackageClick = {}, onMessageShown = {},
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 900, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TrackHomeDarkPreview() = TrackHomePreview()
