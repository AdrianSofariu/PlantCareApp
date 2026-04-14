package com.example.nativeplantapp.presentation.upsert

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDatePickerDialog(
    initialDateTime: LocalDateTime,
    onDateSelected: (LocalDateTime) -> Unit,
    onShowTimePicker: () -> Unit,
    onDismiss: () -> Unit
) {
    // Convert LocalDateTime to Millis for the DatePickerState
    val initialMillis = initialDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val selectedMillis = datePickerState.selectedDateMillis
                    if (selectedMillis != null) {
                        val newDate = Instant.ofEpochMilli(selectedMillis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime()
                            .toLocalDate()

                        // Update date while keeping the current time
                        val newDateTime = initialDateTime
                            .withYear(newDate.year)
                            .withMonth(newDate.monthValue)
                            .withDayOfMonth(newDate.dayOfMonth)

                        onDateSelected(newDateTime)
                        onShowTimePicker() // Move to the time picker
                    }
                    onDismiss()
                }
            ) { Text("Next (Time)") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

/**
 * Composable for displaying the Material 3 Time Picker Dialog within an AlertDialog.
 *
 * @param initialDateTime The current LocalDateTime to pre-select the time from.
 * @param onTimeSelected Callback providing the newly selected time (retains the original date).
 * @param onDismiss Callback to hide the dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantTimePickerDialog(
    initialDateTime: LocalDateTime,
    onTimeSelected: (LocalDateTime) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialDateTime.hour,
        initialMinute = initialDateTime.minute
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Time") },
        text = { TimePicker(state = timePickerState) },
        confirmButton = {
            TextButton(
                onClick = {
                    val newDateTime = initialDateTime
                        .withHour(timePickerState.hour)
                        .withMinute(timePickerState.minute)
                    onTimeSelected(newDateTime)
                    onDismiss()
                }
            ) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}