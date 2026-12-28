package org.mobile.resort.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ExploreScreen(
    name: String,
    state: ExploreState,
    onRetryStay: () -> Unit,
    onRetryRoomTypes: () -> Unit,
    onRetryPlaces: () -> Unit,
    onOpenStay: (String) -> Unit,
    onSearchRooms: () -> Unit,
    onOpenPlace: (String) -> Unit,
) {
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ExploreHero(name) }
        state.stayError?.let { message ->
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(message, Modifier.weight(1f), color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onRetryStay) { Text("Thử lại") }
                }
            }
        }
        state.stay?.let { stay -> item { StayCard(stay, onClick = { onOpenStay(stay.id) }) } }
        item {
            Button(
                onClick = onSearchRooms,
                modifier = Modifier.fillMaxWidth(),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ),
            ) {
                Text("Tìm phòng")
            }
        }
        item { Text("Loại phòng", style = MaterialTheme.typography.titleLarge) }
        item { RoomTypeRow(state.roomTypes, onRetryRoomTypes, onSearchRooms) }
        item { Text("Địa điểm trong resort", style = MaterialTheme.typography.titleLarge) }
        placeItems(state.places, category, { category = it }, onRetryPlaces, onOpenPlace)
    }
}
