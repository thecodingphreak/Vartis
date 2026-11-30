package com.vartis.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vartis.app.domain.model.Deadline
import com.vartis.app.ui.theme.VartisCard
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextSecondary
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** "Watch until" row: stop watching after a chosen date, or keep watching. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeadlineControl(
    deadline: Deadline,
    onDeadlineChange: (Deadline) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by remember { mutableStateOf(false) }

    Surface(
        onClick = { showPicker = true },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = androidx.compose.ui.graphics.Color.Transparent,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTile(VartisIcons.Calendar)
            Column(Modifier.weight(1f)) {
                Text("Watch until", style = MaterialTheme.typography.titleSmall, color = VartisTextPrimary)
                Text(deadlineLabel(deadline), style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
            }
            if (deadline is Deadline.On) {
                IconButton(onClick = { onDeadlineChange(Deadline.None) }) {
                    Icon(VartisIcons.Close, contentDescription = "Clear date", tint = VartisTextSecondary, modifier = Modifier.size(18.dp))
                }
            } else {
                Text("Set date", style = MaterialTheme.typography.labelMedium, color = VartisEmerald)
            }
        }
    }

    if (showPicker) {
        val initialMillis = (deadline as? Deadline.On)?.date
            ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        onDeadlineChange(Deadline.On(date))
                    }
                    showPicker = false
                }) { Text("Set", color = VartisEmerald) }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel", color = VartisTextSecondary) } },
            colors = DatePickerDefaults.colors(containerColor = VartisCard),
        ) {
            DatePicker(state = datePickerState, colors = DatePickerDefaults.colors(containerColor = VartisCard))
        }
    }
}

fun deadlineLabel(deadline: Deadline): String = when (deadline) {
    is Deadline.None -> "Until the announcement is found"
    is Deadline.On -> "Until " + deadline.date.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
}
