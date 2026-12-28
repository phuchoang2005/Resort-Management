package org.mobile.resort.admin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import org.mobile.resort.admin.R

private class AdminSection(val title: String, val detail: String, val icon: Int, val open: () -> Unit)

@Composable
fun AdminHomeScreen(
    onRoomTypes: () -> Unit,
    onRooms: () -> Unit,
    onServices: () -> Unit,
    onServiceSlots: () -> Unit,
    onStaff: () -> Unit,
    onMessages: () -> Unit,
) {
    val sections =
        listOf(
            AdminSection("Loại phòng", "Giá và sức chứa", R.drawable.ic_hotel, onRoomTypes),
            AdminSection("Phòng", "Số phòng, trạng thái", R.drawable.ic_meeting_room, onRooms),
            AdminSection("Dịch vụ", "Spa, ăn uống, trải nghiệm", R.drawable.ic_spa, onServices),
            AdminSection("Khung dịch vụ", "Giờ mở và số chỗ", R.drawable.ic_schedule, onServiceSlots),
            AdminSection("Nhân viên", "Tài khoản nhân viên", R.drawable.ic_badge, onStaff),
            AdminSection("Tin nhắn", "Trao đổi nội bộ", R.drawable.ic_forum, onMessages),
        )
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(sections) { section ->
            Card(onClick = section.open, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        painterResource(section.icon),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(section.title, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleMedium)
                    Text(section.detail, style = MaterialTheme.typography.bodySmall, minLines = 2, maxLines = 2)
                }
            }
        }
    }
}
