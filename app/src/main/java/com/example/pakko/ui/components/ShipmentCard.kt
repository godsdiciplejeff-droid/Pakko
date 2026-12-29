package com.example.pakko.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.domain.model.TrackedPackage
import com.example.pakko.ui.util.TimeFormat

/** Active-shipment card: title + status, carrier/number, progress, latest update + ETA. */
@Composable
fun ShipmentCard(pkg: TrackedPackage, onClick: () -> Unit, modifier: Modifier = Modifier) {
    PakkoCard(onClick = onClick, modifier = modifier) {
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
        Spacer(Modifier.height(14.dp))
        ShipmentProgressBar(pkg.status)
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                shipmentSummary(pkg),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            pkg.latestEvent?.let {
                Spacer(Modifier.width(8.dp))
                Text(
                    TimeFormat.relative(it.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** "Out for delivery · Arriving by 5:30 PM", "Weather delay in Reno, NV · Est. Dec 31". */
fun shipmentSummary(pkg: TrackedPackage): String {
    val latest = pkg.latestEvent
    val headline = when {
        latest == null -> pkg.status.displayName
        pkg.status == PackageStatus.EXCEPTION && latest.location != null -> "${latest.description} in ${latest.location}"
        else -> latest.description
    }
    val eta = pkg.estimatedDelivery?.let { TimeFormat.etaShort(it) }
    return listOfNotNull(headline, eta).joinToString(" · ")
}
