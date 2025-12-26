package dev.mfataka.parkingsystem.repository

import dev.mfataka.parkingsystem.api.ApiClients
import dev.mfataka.parkingsystem.api.ParkingApi
import dev.mfataka.parkingsystem.dto.HolidayDto
import java.time.LocalDate

class CalendarRepository(private val api: ParkingApi = ApiClients.parkingApi) {

    suspend fun getHolidays(): List<HolidayDto> =
        api.getHolidays().data ?: emptyList()

    fun toBlockedDates(holidays: List<HolidayDto>): Set<LocalDate> =
        holidays.flatMap { h ->
            generateSequence(h.startDate) { it.plusDays(1) }
                .takeWhile { it <= h.endDate }
                .toList()
        }.toSet()
}