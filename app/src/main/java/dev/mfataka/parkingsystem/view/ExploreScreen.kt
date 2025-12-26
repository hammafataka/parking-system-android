package dev.mfataka.parkingsystem.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.mfataka.parkingsystem.components.LocationChips
import dev.mfataka.parkingsystem.components.StatusChip
import dev.mfataka.parkingsystem.enums.SlotStatus
import dev.mfataka.parkingsystem.state.UiState
import dev.mfataka.parkingsystem.viewmodel.ExploreViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(vm: ExploreViewModel = viewModel()) {

    var selectedLocation by remember { mutableStateOf("All") }

    LaunchedEffect(Unit) { vm.load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Explore") },
                actions = {
                    IconButton(onClick = { vm.load() }) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            when (val s = vm.state) {
                is UiState.Loading -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text("Loading slots…", style = MaterialTheme.typography.bodyMedium)
                }

                is UiState.Error -> {
                    Text("Failed: ${s.message}", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { vm.load() }) { Text("Retry") }
                }

                is UiState.Success -> {
                    val allSlots = s.data

                    val locations = remember(allSlots) {
                        listOf("All") + allSlots.map { it.location }.distinct().sorted()
                    }

                    Text("Locations", style = MaterialTheme.typography.titleMedium)

                    LocationChips(
                        selectedLocation = selectedLocation,
                        onSelect = { selectedLocation = it },
                        locations = locations
                    )

                    val filtered = if (selectedLocation == "All")
                        allSlots
                    else
                        allSlots.filter { it.location == selectedLocation }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ElevatedCard(modifier = Modifier.weight(1f)) {
                            Column(
                                Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Outlined.LocalParking, contentDescription = null)
                                Text("Total", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${filtered.size} slots",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        ElevatedCard(modifier = Modifier.weight(1f)) {
                            val availableCount =
                                filtered.count { it.status == SlotStatus.AVAILABLE }
                            Column(
                                Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                                Text("Available", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "$availableCount now",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Text("Slots", style = MaterialTheme.typography.titleMedium)

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filtered) { slot ->
                            Card(
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                onClick = { /* slot details later */ }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.ConfirmationNumber,
                                        contentDescription = null
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            "Slot ${slot.code}",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Outlined.Place, contentDescription = null)
                                            Text(
                                                slot.location,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                    StatusChip(slot.status)
                                }
                            }
                        }
                    }
                }

                UiState.Idle -> TODO()
            }
        }
    }
}