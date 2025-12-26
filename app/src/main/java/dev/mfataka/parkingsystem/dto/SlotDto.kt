package dev.mfataka.parkingsystem.dto

import dev.mfataka.parkingsystem.enums.SlotStatus


data class SlotDto(
    val id: String? = null,
    val name: String,
    val garageName: String,
    val available: Boolean,
    val reservedBy: String? = null
)
data class ParkingSlotUi(
    val code: String,
    val location: String,
    val status: SlotStatus
)

fun SlotDto.toUi(): ParkingSlotUi =
    ParkingSlotUi(
        code = name,
        location = garageName,
        status = if (available) SlotStatus.AVAILABLE else SlotStatus.OCCUPIED
    )