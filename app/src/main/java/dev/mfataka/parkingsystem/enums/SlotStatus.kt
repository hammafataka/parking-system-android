package dev.mfataka.parkingsystem.enums

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.ui.graphics.vector.ImageVector

enum class SlotStatus {
    AVAILABLE, OCCUPIED, RESERVED;

    fun isAvailable(): Boolean {
        return this == AVAILABLE
    }

    fun icon(): ImageVector {
        return if (isAvailable()) Icons.Outlined.CheckCircle else Icons.Outlined.LocationOff
    }
}