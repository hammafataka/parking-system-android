package dev.mfataka.parkingsystem.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mfataka.parkingsystem.dto.ParkingSlotUi
import dev.mfataka.parkingsystem.dto.toUi
import dev.mfataka.parkingsystem.repository.SlotRepository
import dev.mfataka.parkingsystem.state.UiState
import kotlinx.coroutines.launch

class ExploreViewModel(
    private val repo: SlotRepository = SlotRepository()
) : ViewModel() {

    var state by mutableStateOf<UiState<List<ParkingSlotUi>>>(UiState.Loading)
        private set

    fun load() {
        viewModelScope.launch {
            state = UiState.Loading
            runCatching {
                repo.getAllSlots().map { it.toUi() }
            }.onSuccess {
                state = UiState.Success(it)
            }.onFailure {
                state = UiState.Error(it.message ?: "Failed to load slots")
            }
        }
    }
}