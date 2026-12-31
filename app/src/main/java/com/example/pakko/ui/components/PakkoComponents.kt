package com.example.pakko.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pakko.R
import com.example.pakko.domain.model.Carrier
import com.example.pakko.domain.model.PackageStatus
import com.example.pakko.ui.theme.MonoText
import com.example.pakko.ui.theme.PakkoTheme

val CardShape = RoundedCornerShape(20.dp)

/** White card with a hairline border, used for every content block in the mockups. */
@Composable
fun PakkoCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val inner: @Composable () -> Unit = { Column(Modifier.padding(contentPadding), content = content) }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = CardShape, border = border, content = inner)
    } else {
        Surface(modifier = modifier.fillMaxWidth(), shape = CardShape, border = border, content = inner)
    }
}

/**
 * App header: logo + wordmark on the left, "N active" pill on the right, and an account menu
 * (signed-in email + sign out) when [onSignOut] is provided.
 */
@Composable
fun PakkoHeader(
    activeCount: Int,
    modifier: Modifier = Modifier,
    accountEmail: String? = null,
    onSignOut: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(R.drawable.ic_pakko_logo), contentDescription = null, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            "Pakko",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
        )
        Spacer(Modifier.weight(1f))
        if (activeCount > 0) {
            Pill(
                text = "$activeCount active",
                container = MaterialTheme.colorScheme.primaryContainer,
                content = MaterialTheme.colorScheme.onPrimaryContainer,
                showDot = true,
                dotColor = MaterialTheme.colorScheme.tertiary,
            )
        }
        if (onSignOut != null) {
            AccountMenu(accountEmail, onSignOut)
        }
    }
}

@Composable
private fun AccountMenu(email: String?, onSignOut: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Outlined.AccountCircle, contentDescription = "Account")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (email != null) {
                Text(
                    email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            DropdownMenuItem(
                text = { Text("Sign out") },
                leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null) },
                onClick = {
                    expanded = false
                    onSignOut()
                },
            )
        }
    }
}

/** "UPS · 1Z999AA10123456784" in monospace. */
@Composable
fun CarrierTrackingLine(carrier: Carrier, trackingNumber: String, modifier: Modifier = Modifier) {
    Text(
        "${carrier.displayName.uppercase()} · $trackingNumber",
        style = MonoText.small,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

/** Thin rounded progress bar tinted by the package status. */
@Composable
fun ShipmentProgressBar(status: PackageStatus, modifier: Modifier = Modifier) {
    val fraction = when (status) {
        PackageStatus.ORDERED -> 0.12f
        PackageStatus.EXCEPTION -> 0.4f
        PackageStatus.IN_TRANSIT -> 0.6f
        PackageStatus.OUT_FOR_DELIVERY -> 0.8f
        PackageStatus.DELIVERED -> 1f
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction)
                .height(6.dp)
                .clip(CircleShape)
                .background(PakkoTheme.statusColors.forStatus(status).accent),
        )
    }
}

/** Horizontal row of pill-shaped filter chips; selected chip is filled dark. */
@Composable
fun <T> PillFilterRow(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Surface(
                onClick = { onSelect(option) },
                shape = CircleShape,
                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Text(
                    label(option),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                )
            }
        }
    }
}

/** Big screen title with an optional trailing element (count or action). */
@Composable
fun ScreenTitle(title: String, modifier: Modifier = Modifier, trailing: @Composable (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(top = 8.dp, bottom = 4.dp),
    )
}

/** Small circular unread indicator. */
@Composable
fun UnreadDot(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.tertiary) {
    Box(modifier.size(8.dp).background(color, CircleShape))
}
