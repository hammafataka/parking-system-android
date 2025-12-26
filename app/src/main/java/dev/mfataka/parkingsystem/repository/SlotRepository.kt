package dev.mfataka.parkingsystem.repository

import dev.mfataka.parkingsystem.api.ApiClients
import dev.mfataka.parkingsystem.api.ParkingApi
import dev.mfataka.parkingsystem.base.BaseResponse
import dev.mfataka.parkingsystem.dto.ReserveSlotRequest
import dev.mfataka.parkingsystem.dto.SlotDto
import dev.mfataka.parkingsystem.dto.SlotRequest
import java.time.LocalDateTime

class SlotRepository(private val api: ParkingApi = ApiClients.parkingApi) {

    suspend fun getAllSlots(): List<SlotDto> =
        api.getAllSlots().data ?: emptyList()

    suspend fun getAvailableSlots(): List<SlotDto> =
        api.getAvailableSlots().data ?: emptyList()

    suspend fun getAvailableSlotsFor(from: LocalDateTime, to: LocalDateTime){
        api.getAvailableSlots()
    }

    suspend fun reserve(
        slotName: String,
        reservedBy: String,
        from: String,
        to: String
    ): SlotDto {
        val res: BaseResponse<SlotDto> = api.reserveSlot(
            ReserveSlotRequest(slotName = slotName, reservedBy = reservedBy, from, to)
        )
        if (!res.isOK || res.data == null) throw IllegalStateException(res.resultMessage)
        return res.data
    }

    suspend fun addSlot(name: String, garageName: String): SlotDto? =
        api.addSlot(SlotRequest(name, garageName)).data
}