package com.example.pakko.ui.addpackage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pakko.domain.model.Carrier
import com.example.pakko.ui.theme.PakkoTheme

@Composable
fun AddPackageScreen(
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
    viewModel: AddPackageViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.savedPackageId) {
        uiState.savedPackageId?.let(onSaved)
    }
    AddPackageContent(
        uiState = uiState,
        onBack = onBack,
        onTrackingNumberChange = viewModel::onTrackingNumberChange,
        onLabelChange = viewModel::onLabelChange,
        onCarrierChange = viewModel::onCarrierChange,
        onSave = viewModel::onSave,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPackageContent(
    uiState: AddPackageUiState,
    onBack: () -> Unit,
    onTrackingNumberChange: (String) -> Unit,
    onLabelChange: (String) -> Unit,
    onCarrierChange: (Carrier) -> Unit,
    onSave: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add package") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = uiState.trackingNumber,
                onValueChange = onTrackingNumberChange,
                label = { Text("Tracking number") },
                isError = uiState.trackingNumberError != null,
                supportingText = uiState.trackingNumberError?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = uiState.label,
                onValueChange = onLabelChange,
                label = { Text("Name (optional)") },
                placeholder = { Text("e.g. New headphones") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Carrier", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Carrier.entries.forEach { carrier ->
                    FilterChip(
                        selected = carrier == uiState.carrier,
                        onClick = { onCarrierChange(carrier) },
                        label = { Text(carrier.displayName) },
                    )
                }
            }
            uiState.saveError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Button(
                onClick = onSave,
                enabled = !uiState.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Start tracking")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddPackagePreview() {
    PakkoTheme {
        AddPackageContent(
            uiState = AddPackageUiState(trackingNumber = "1Z999", trackingNumberError = "Tracking number looks too short"),
            onBack = {}, onTrackingNumberChange = {}, onLabelChange = {}, onCarrierChange = {}, onSave = {},
        )
    }
}
