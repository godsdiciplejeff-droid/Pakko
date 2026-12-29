package com.example.pakko.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pakko.domain.model.PackageStatus

@Composable
fun StatusChip(status: PackageStatus, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (status) {
        PackageStatus.DELIVERED -> colors.primaryContainer to colors.onPrimaryContainer
        PackageStatus.OUT_FOR_DELIVERY -> colors.tertiaryContainer to colors.onTertiaryContainer
        PackageStatus.EXCEPTION -> colors.errorContainer to colors.onErrorContainer
        else -> colors.secondaryContainer to colors.onSecondaryContainer
    }
    StatusChipSurface(status.displayName, container, content, modifier)
}

@Composable
private fun StatusChipSurface(text: String, container: Color, content: Color, modifier: Modifier) {
    Surface(color = container, contentColor = content, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
