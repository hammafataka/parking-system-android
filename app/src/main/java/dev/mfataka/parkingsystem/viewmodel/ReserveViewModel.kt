package dev.mfataka.parkingsystem.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mfataka.parkingsystem.dto.SlotDto
import dev.mfataka.parkingsystem.repository.SlotRepository
import dev.mfataka.parkingsystem.state.UiState
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ReserveViewModel(
    private val repo: SlotRepository = SlotRepository()
) : ViewModel() {
    private val ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    var slotsState by mutableStateOf<UiState<List<SlotDto>>>(UiState.Loading)
        private set

    var reserveState by mutableStateOf<UiState<SlotDto>>(UiState.Idle)
        private set

    fun loadAvailableSlots() {
        viewModelScope.launch {
            slotsState = UiState.Loading
            runCatching { repo.getAvailableSlots() }
                .onSuccess { slotsState = UiState.Success(it) }
                .onFailure { slotsState = UiState.Error(it.message ?: "Failed loading slots") }
        }
    }

    fun reserve(slotName: String, reservedBy: String, from: LocalDateTime, to: LocalDateTime) {
        viewModelScope.launch {
            reserveState = UiState.Loading
            runCatching { repo.reserve(slotName, reservedBy, from.format(ISO), to.format(ISO)) }
                .onSuccess {
                    reserveState = UiState.Success(it)
                }
                .onFailure { reserveState = UiState.Error(it.message ?: "Reserve failed") }
        }
    }

    fun clearReserveState() {
        reserveState = UiState.Idle
    }
}