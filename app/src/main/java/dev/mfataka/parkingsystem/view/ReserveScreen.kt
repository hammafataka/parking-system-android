package dev.mfataka.parkingsystem.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.mfataka.parkingsystem.base.Session
import dev.mfataka.parkingsystem.dto.SlotDto
import dev.mfataka.parkingsystem.state.UiState
import dev.mfataka.parkingsystem.viewmodel.ReserveViewModel
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReserveScreen(vm: ReserveViewModel = viewModel()) {

    val snackbar = remember { SnackbarHostState() }
    val slotsState = vm.slotsState
    val reserveState = vm.reserveState

    var selectedSlotName by rememberSaveable { mutableStateOf<String?>(null) }

    var fromDate by rememberSaveable { mutableStateOf<LocalDateTime?>(null) }
    var tillDate by rememberSaveable { mutableStateOf<LocalDateTime?>(null) }

    var showPicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.loadAvailableSlots()
    }
    LaunchedEffect(reserveState) {
        when (reserveState) {
            is UiState.Success -> {
                snackbar.showSnackbar("Reserved successfully: ${(reserveState as UiState.Success).data.name}")
                selectedSlotName = null
                fromDate = null
                tillDate = null
                vm.clearReserveState()
                vm.loadAvailableSlots()
            }

            is UiState.Error -> {
                snackbar.showSnackbar((reserveState as UiState.Error).message)
                vm.clearReserveState()
            }

            else -> Unit
        }
    }

    val hasValidRange =
        fromDate != null &&
                tillDate != null &&
                !fromDate!!.isAfter(tillDate)
    val showRangeError = remember(fromDate, tillDate) {
        val f = fromDate
        val t = tillDate
        f != null && t != null && f > t
    }

    if (showPicker) {

        val state = rememberDateRangePickerState(
            initialSelectedStartDate = fromDate?.toLocalDate(),
            initialSelectedEndDate = tillDate?.toLocalDate()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        fromDate = state.selectedStartDateMillis?.toLocalDateTime()
                        tillDate = state.selectedEndDateMillis?.toLocalDateTime()
                        showPicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) {
            DateRangePicker(state = state)
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reserve") },
                actions = {
                    IconButton(onClick = { vm.loadAvailableSlots() }) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            val reservedBy = Session.userName
            if (reservedBy == null) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Not logged in", style = MaterialTheme.typography.titleMedium)
                        Text("Please log in before reserving a slot.")
                    }
                }
                return@Column
            }

            Text("Reservation period", style = MaterialTheme.typography.titleMedium)

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { showPicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    val message = when {
                        fromDate == null && tillDate == null -> "Select date range"
                        fromDate != null && tillDate == null -> "From: $fromDate"
                        fromDate == null && tillDate != null -> "Till: $tillDate"
                        else -> "Period: $fromDate → $fromDate"
                    }
                    Text(message)
                }
            }

            if (showRangeError) {
                Text(
                    "Invalid period: 'From' must be before (or same as) 'Till'.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text("Available slots", style = MaterialTheme.typography.titleMedium)

            when (slotsState) {
                is UiState.Loading -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                is UiState.Error -> {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "Failed to load slots",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(slotsState.message)
                        }
                    }
                }

                is UiState.Success -> {
                    val slots = slotsState.data

                    if (slots.isEmpty()) {
                        Text("No available slots right now.")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(slots) { slot ->
                                SlotPickRow(
                                    slot = slot,
                                    selected = selectedSlotName == slot.name,
                                    onSelect = { selectedSlotName = slot.name }
                                )
                            }
                        }
                    }
                }

                is UiState.Idle -> Unit
            }

            val reserving = reserveState is UiState.Loading

            val canReserve = !reserving && selectedSlotName != null && hasValidRange

            Button(
                enabled = canReserve,
                onClick = {
                    vm.reserve(
                        slotName = selectedSlotName!!,
                        reservedBy = reservedBy,
                        from = fromDate!!,
                        to = tillDate!!
                    )
                    vm.loadAvailableSlots()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (reserving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Reserving…")
                } else if (slotsState is UiState.Success) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Confirm reservation")
                } else {
                    Icon(Icons.Outlined.Error, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Something went wrong!")
                }
            }
        }
    }
}

@Composable
private fun SlotPickRow(
    slot: SlotDto,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Card(onClick = onSelect) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Outlined.LocalParking, contentDescription = null)
            Column(Modifier.weight(1f)) {
                Text("Slot ${slot.name}", style = MaterialTheme.typography.titleMedium)
                Text(slot.garageName, style = MaterialTheme.typography.bodyMedium)
            }
            RadioButton(selected = selected, onClick = onSelect)
        }
    }
}


private fun Long.toLocalDateTime(): LocalDateTime {
    return Instant
        .ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .atStartOfDay()
}