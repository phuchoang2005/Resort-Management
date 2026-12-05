package org.mobile.resort.services.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ServiceDateSelector(selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    val zone = ZoneId.of("Asia/Ho_Chi_Minh")
    val formatter = DateTimeFormatter.ofPattern("EEE, dd/MM", Locale("vi", "VN"))

    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        (1L..3L).forEach { offset ->
            val date = LocalDate.now(zone).plusDays(offset)
            FilterChip(
                selected = date == selectedDate,
                onClick = { onDateSelected(date) },
                label = { Text(date.format(formatter)) },
            )
        }
    }
}
