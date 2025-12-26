package dev.mfataka.parkingsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun LocationChips(
    selectedLocation: String,
    onSelect: (String) -> Unit,
    locations: List<String>
) {
    val locations = listOf("All", "Garage 1", "Garage 2", "Garage 3")

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 8.dp)
    ) {
        items(locations) { loc ->
            FilterChip(
                selected = selectedLocation == loc,
                onClick = { onSelect(loc) },
                label = {
                    Text(
                        text = loc,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    if (selectedLocation == loc) {
                        Icon(Icons.Outlined.Check, contentDescription = null)
                    } else {
                        Icon(Icons.Outlined.Place, contentDescription = null)
                    }
                }
            )
        }
    }
}