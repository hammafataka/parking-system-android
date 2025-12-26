package dev.mfataka.parkingsystem.api

import dev.mfataka.parkingsystem.base.BaseResponse
import dev.mfataka.parkingsystem.dto.HolidayDto
import dev.mfataka.parkingsystem.dto.RegisterUserRequest
import dev.mfataka.parkingsystem.dto.ReserveSlotRequest
import dev.mfataka.parkingsystem.dto.SlotDto
import dev.mfataka.parkingsystem.dto.SlotRequest
import dev.mfataka.parkingsystem.dto.UserResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ParkingApi {

    // -------- Slots --------
    @GET("/api/v1/slots/all")
    suspend fun getAllSlots(): BaseResponse<List<SlotDto>>

    @GET("/api/v1/slots/all/available")
    suspend fun getAvailableSlots(): BaseResponse<List<SlotDto>>

    @GET("/api/v1/slots/all/available")
    suspend fun getAvailableSlotsFor(): BaseResponse<List<SlotDto>>

    @POST("/api/v1/slots/add")
    suspend fun addSlot(@Body request: SlotRequest): BaseResponse<SlotDto>

    @POST("/api/v1/slots/reserve")
    suspend fun reserveSlot(@Body req: ReserveSlotRequest): BaseResponse<SlotDto>

    // -------- Calendar --------
    @GET("/api/v1/calendar/holidays")
    suspend fun getHolidays(): BaseResponse<List<HolidayDto>>

    // -------- User --------
    @POST("/api/v1/users/register")
    suspend fun register(@Body request: RegisterUserRequest): BaseResponse<Unit>

    @GET("/api/v1/users/current")
    suspend fun currentUser(): UserResponse?
}