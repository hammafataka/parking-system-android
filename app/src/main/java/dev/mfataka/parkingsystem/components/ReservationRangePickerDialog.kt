package dev.mfataka.parkingsystem.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationRangePickerDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (from: LocalDateTime, till: LocalDateTime) -> Unit,
    initialFrom: LocalDateTime? = null,
    initialTill: LocalDateTime? = null
) {
    if (!show) return

    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialFrom?.toUtcMillisForPicker(),
        initialSelectedEndDateMillis = initialTill?.toUtcMillisForPicker()
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = state.selectedStartDateMillis != null &&
                        state.selectedEndDateMillis != null,
                onClick = {
                    val from = state.selectedStartDateMillis!!
                        .toLocalDate()
                        .atStartOfDay()

                    val till = state.selectedEndDateMillis!!
                        .toLocalDate()
                        .atStartOfDay()

                    onConfirm(from, till)
                    onDismiss()
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Select reservation period") },
        text = {
            DateRangePicker(state = state)
        }
    )
}
private fun LocalDateTime.toLabel(): String =
    format(DateTimeFormatter.ISO_LOCAL_DATE)

private fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

private fun LocalDateTime.toUtcMillisForPicker(): Long =
    this.toLocalDate()
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()