package dev.mfataka.parkingsystem.dto

import com.fasterxml.jackson.annotation.JsonFormat
import java.time.LocalDate

data class HolidayDto(
    val name: List<HolidayNameDto>,
    @JsonFormat(pattern = "yyyy-MM-dd")
    val startDate: LocalDate,
    @JsonFormat(pattern = "yyyy-MM-dd")
    val endDate: LocalDate
)

data class HolidayNameDto(
    val language: String?,
    val text: String?
)