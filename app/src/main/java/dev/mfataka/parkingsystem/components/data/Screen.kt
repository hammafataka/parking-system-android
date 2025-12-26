package dev.mfataka.parkingsystem.components.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Home : Screen(
        route = "home",
        label = "Home",
        icon = Icons.Outlined.Home
    )

    data object Explore : Screen(
        route = "explore",
        label = "Explore",
        icon = Icons.Outlined.Place
    )

    data object Profile : Screen(
        route = "profile",
        label = "Profile",
        icon = Icons.Outlined.Person
    )

    data object Reserve : Screen(
        route = "reserve",
        label = "Reserve",
        icon = Icons.Outlined.EventAvailable
    )
}

val bottomScreens = listOf(Screen.Home, Screen.Explore, Screen.Reserve, Screen.Profile)