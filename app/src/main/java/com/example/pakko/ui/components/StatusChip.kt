package com.example.pakko.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.ui.theme.PakkoTheme

/** Status pill. Live statuses (out for delivery) get a leading dot like the mockups. */
@Composable
fun StatusChip(status: PackageStatus, modifier: Modifier = Modifier) {
    val colors = PakkoTheme.statusColors.forStatus(status)
    Pill(
        text = status.displayName,
        container = colors.container,
        content = colors.content,
        showDot = status == PackageStatus.OUT_FOR_DELIVERY,
        dotColor = colors.accent,
        modifier = modifier,
    )
}

@Composable
fun Pill(
    text: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
    showDot: Boolean = false,
    dotColor: Color = content,
) {
    Row(
        modifier = modifier
            .background(container, CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (showDot) Box(Modifier.size(6.dp).background(dotColor, CircleShape))
        Text(text, style = MaterialTheme.typography.labelMedium, color = content)
    }
}
