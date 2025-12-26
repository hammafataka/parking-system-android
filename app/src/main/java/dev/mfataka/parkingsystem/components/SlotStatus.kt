package dev.mfataka.parkingsystem.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import dev.mfataka.parkingsystem.enums.SlotStatus


@Composable
fun StatusChip(status: SlotStatus) {
    val (text, color) = when (status) {
        SlotStatus.AVAILABLE -> "Available" to MaterialTheme.colorScheme.tertiary
        SlotStatus.OCCUPIED -> "Occupied" to MaterialTheme.colorScheme.error
        SlotStatus.RESERVED -> "Reserved" to MaterialTheme.colorScheme.primary
    }

    AssistChip(
        onClick = {},
        label = { Text(text) },
        leadingIcon = {
            Icon(
                imageVector = status.icon(),
                contentDescription = null,
                tint = color
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = color.copy(alpha = 0.10f),
            labelColor = MaterialTheme.colorScheme.onSurface
        )
    )
}