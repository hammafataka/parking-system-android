package dev.mfataka.parkingsystem.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.mfataka.parkingsystem.base.Session
import dev.mfataka.parkingsystem.dto.UserResponse
import dev.mfataka.parkingsystem.state.UiState
import dev.mfataka.parkingsystem.viewmodel.ProfileViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(vm: ProfileViewModel = viewModel()) {
    val user: UserResponse? = Session.user
    val isLoggedIn = user != null

    var tab by rememberSaveable { mutableIntStateOf(0) }

    var loginUser by rememberSaveable { mutableStateOf("") }
    var loginPass by rememberSaveable { mutableStateOf("") }

    var fullName by rememberSaveable { mutableStateOf("") }
    var signupUser by rememberSaveable { mutableStateOf("") }
    var signupPass by rememberSaveable { mutableStateOf("") }
    var reservedSlot by rememberSaveable { mutableStateOf("") }

    var notificationsEnabled by rememberSaveable { mutableStateOf(Session.notificationsEnabled) }
    var preferredGarage by rememberSaveable { mutableStateOf(Session.preferredGarage) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                actions = {
                    IconButton(onClick = { /* settings later */ }) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Outlined.AccountCircle, contentDescription = null)

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            if (isLoggedIn) "Employee Account" else "Guest",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            if (isLoggedIn) "Signed in as ${user?.name} (${user?.role})"
                            else "Please log in to manage preferences",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (isLoggedIn) {
                            Text(
                                "Reserved slot: ${user?.reservedSlot ?: "-"}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    if (isLoggedIn) {
                        Button(onClick = { vm.logout() }) {
                            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Logout")
                        }
                    }
                }
            }

            if (!isLoggedIn) {

                val authState = vm.authState

                if (authState is UiState.Error) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Authentication failed",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(authState.message, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { vm.clearState() }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Close")
                            }
                        }
                    }
                }

                Card {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        SecondaryTabRow(selectedTabIndex = tab) {
                            Tab(
                                selected = tab == 0,
                                onClick = { tab = 0 },
                                text = { Text("Login") })
                            Tab(
                                selected = tab == 1,
                                onClick = { tab = 1 },
                                text = { Text("Sign up") })
                        }

                        if (tab == 0) {
                            Text("Login", style = MaterialTheme.typography.titleMedium)

                            OutlinedTextField(
                                value = loginUser,
                                onValueChange = { loginUser = it },
                                label = { Text("Username") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Person,
                                        contentDescription = null
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = loginPass,
                                onValueChange = { loginPass = it },
                                label = { Text("Password") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Lock,
                                        contentDescription = null
                                    )
                                },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            val loading = authState is UiState.Loading

                            Button(
                                enabled = !loading && loginUser.isNotBlank() && loginPass.isNotBlank(),
                                onClick = { vm.login(loginUser.trim(), loginPass) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (loading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text("Signing in…")
                                } else {
                                    Icon(
                                        Icons.AutoMirrored.Outlined.Login,
                                        contentDescription = null
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Login")
                                }
                            }
                        } else {
                            Text("Sign up", style = MaterialTheme.typography.titleMedium)

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full name") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Badge,
                                        contentDescription = null
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = signupUser,
                                onValueChange = { signupUser = it },
                                label = { Text("Username") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.PersonAdd,
                                        contentDescription = null
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = signupPass,
                                onValueChange = { signupPass = it },
                                label = { Text("Password") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Lock,
                                        contentDescription = null
                                    )
                                },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = reservedSlot,
                                onValueChange = { reservedSlot = it },
                                label = { Text("Reserved slot (e.g. A01)") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.LocalParking,
                                        contentDescription = null
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            val loading = authState is UiState.Loading

                            Button(
                                enabled = !loading &&
                                        fullName.isNotBlank() &&
                                        signupUser.isNotBlank() &&
                                        signupPass.isNotBlank() &&
                                        reservedSlot.isNotBlank(),
                                onClick = {
                                    vm.register(
                                        name = fullName.trim(),
                                        userName = signupUser.trim(),
                                        password = signupPass,
                                        reservedSlot = reservedSlot.trim()
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (loading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text("Creating…")
                                } else {
                                    Icon(Icons.Outlined.AppRegistration, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Create account")
                                }
                            }

                            Text(
                                "After creating your account, go to Login tab to sign in.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Preferences (local-only)
            Text("Preferences", style = MaterialTheme.typography.titleMedium)

            Card(elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.NotificationsActive, contentDescription = null)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notifications", style = MaterialTheme.typography.titleSmall)
                        Text("Availability & updates", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = {
                            notificationsEnabled = it
                            Session.notificationsEnabled = it
                        }
                    )
                }
            }

            Card(elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Outlined.Place, contentDescription = null)
                        Column {
                            Text("Preferred location", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Used for default filtering & recommendations",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    listOf("Garage 1", "Garage 2", "Garage 3").forEach { option ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                RadioButton(
                                    selected = preferredGarage == option,
                                    onClick = {
                                        preferredGarage = option
                                        Session.preferredGarage = option
                                    }
                                )
                                Text(option, style = MaterialTheme.typography.bodyLarge)
                            }
                            if (preferredGarage == option) {
                                Icon(Icons.Outlined.Star, contentDescription = null)
                            }
                        }
                    }
                }
            }

            // Help/About
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(onClick = { /* help later */ }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Help")
                }
                OutlinedButton(onClick = { /* about later */ }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Outlined.Info, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("About")
                }
            }
        }
    }
}