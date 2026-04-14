package com.example.nativeplantapp.presentation.plantlist

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.concurrent.TimeUnit

@Composable
fun LastWateredRow(lastWatered: LocalDateTime, iconSize: Float) {
    val now = LocalDateTime.now()
    val diffDays = ChronoUnit.DAYS.between(lastWatered, now).toInt()

    val (label, color) = when (diffDays) {
        0 -> "Today" to MaterialTheme.colorScheme.primary
        1 -> "Yesterday" to MaterialTheme.colorScheme.primary
        in 2..2 -> "$diffDays days ago" to MaterialTheme.colorScheme.primary
        in 3..6 -> "$diffDays days ago" to MaterialTheme.colorScheme.tertiary // warning color
        else -> "$diffDays days ago" to MaterialTheme.colorScheme.error // overdue
    }

    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.WaterDrop,
            contentDescription = "Water Drop",
            tint = color,
            modifier = Modifier.size(iconSize.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "Last watered: $label",
            fontSize = iconSize.sp,
            color = color
        )
    }
}