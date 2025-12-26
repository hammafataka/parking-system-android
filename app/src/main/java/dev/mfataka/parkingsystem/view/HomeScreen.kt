package dev.mfataka.parkingsystem.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.mfataka.parkingsystem.base.Session
import dev.mfataka.parkingsystem.components.StatusChip
import dev.mfataka.parkingsystem.enums.SlotStatus
import dev.mfataka.parkingsystem.repository.SlotRepository
import dev.mfataka.parkingsystem.state.UiState
import kotlinx.coroutines.launch

data class LastSlotUi(
    val slotName: String,
    val garageName: String,
    val status: SlotStatus
)

class HomeViewModel(private val slotRepo: SlotRepository = SlotRepository()) : ViewModel() {

    var state by mutableStateOf<UiState<LastSlotUi>>(UiState.Loading)
        private set

    fun load() {
        val user = Session.user ?: run {
            state = UiState.Error("Not logged in")
            return
        }
        val reserved = user.reservedSlot.takeIf { it.isNotBlank() }
            ?: run {
                state = UiState.Error("No reservedSlot set for this user")
                return
            }

        viewModelScope.launch {
            state = UiState.Loading
            runCatching {
                val all = slotRepo.getAllSlots()
                val slot = all.firstOrNull { it.name == reserved }
                if (slot == null) {
                    LastSlotUi(reserved, "Unknown", SlotStatus.OCCUPIED)
                } else {
                    LastSlotUi(
                        slotName = slot.name,
                        garageName = slot.garageName,
                        status = if (slot.available) SlotStatus.AVAILABLE else SlotStatus.OCCUPIED
                    )
                }
            }.onSuccess {
                state = UiState.Success(it)
            }.onFailure {
                state = UiState.Error(it.message ?: "Failed to load slot")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: HomeViewModel = viewModel()) {

    val user = Session.user

    LaunchedEffect(user?.reservedSlot) {
        vm.load()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Home") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.WavingHand,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Welcome back${if (user?.name != null) ", ${user.name}" else ""} 👋",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "Quick view of your reserved slot",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            when (val s = vm.state) {
                is UiState.Loading -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text("Loading your slot…")
                }

                is UiState.Error -> {
                    Card {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Home unavailable", style = MaterialTheme.typography.titleMedium)
                            Text(s.message, color = MaterialTheme.colorScheme.error)
                            Text("Go to Profile and log in (or ensure reservedSlot is set).")
                        }
                    }
                }

                is UiState.Success -> {
                    val last = s.data

                    Card(elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.LocalParking, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Reserved slot", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.weight(1f))
                                StatusChip(last.status)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.ConfirmationNumber, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Slot: ${last.slotName}",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Place, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Location: ${last.garageName}",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { /* reserve later */ },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Directions, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Reserve")
                                }
                                OutlinedButton(
                                    onClick = { /* details later */ },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Info, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Details")
                                }
                            }
                        }
                    }
                }

                else -> {}
            }
        }
    }
}