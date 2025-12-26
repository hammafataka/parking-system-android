package dev.mfataka.parkingsystem.dto

import java.time.LocalDateTime


data class ReserveSlotRequest(
    val slotName: String,
    val reservedBy: String,
    val reservedFrom: String,
    val reservedUntil: String
)