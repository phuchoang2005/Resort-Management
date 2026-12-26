package org.mobile.resort.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.mobile.resort.staff.data.StaffRepository

private data class StaffDestination(val title: String, val description: String, val count: Int, val onClick: () -> Unit)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffHome(
    fullName: String,
    repository: StaffRepository,
    onBookings: () -> Unit,
    onServices: () -> Unit,
    onCustomServices: () -> Unit,
    onRequests: () -> Unit,
    onRooms: () -> Unit,
    onMessaging: () -> Unit,
    onLogout: () -> Unit,
) {
    var reloadToken by rememberSaveable { mutableIntStateOf(0) }
    var loadError by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(repository, reloadToken) {
        val results = listOf(repository.loadBookings(), repository.loadServiceBookings(), repository.loadRequests(), repository.loadRooms())
        loadError = results.firstNotNullOfOrNull { it.exceptionOrNull()?.message }
    }
    val bookings by repository.bookings.collectAsStateWithLifecycle()
    val services by repository.serviceBookings.collectAsStateWithLifecycle()
    val customServices by repository.customServiceRequests.collectAsStateWithLifecycle()
    val requests by repository.requests.collectAsStateWithLifecycle()
    val rooms by repository.rooms.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val destinations = when (selectedTab) {
        0 -> listOf(StaffDestination("Đặt phòng", "Check-in, hóa đơn và check-out", bookings.size, onBookings))
        1 -> listOf(
            StaffDestination("Dịch vụ", "Xử lý lượt đặt dịch vụ", services.size, onServices),
            StaffDestination("Dịch vụ riêng", "Báo giá và từ chối yêu cầu tùy chỉnh", customServices.size, onCustomServices),
            StaffDestination("Yêu cầu", "Tiếp nhận và hoàn tất yêu cầu", requests.size, onRequests),
            StaffDestination("Tin nhắn", "Trao đổi với khách và đồng nghiệp", 0, onMessaging),
        )
        else -> listOf(StaffDestination("Trạng thái phòng", "Bảo trì và yêu cầu dọn phòng", rooms.size, onRooms))
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Nhân viên") },
                    actions = { TextButton(onClick = onLogout) { Text("Đăng xuất") } },
                )
                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    listOf("Hôm nay", "Công việc", "Phòng").forEachIndexed { index, label ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Xin chào, $fullName", style = MaterialTheme.typography.headlineSmall)
                    Text("Chọn công việc cần xử lý", style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (loadError != null) item {
                Column {
                    Text(loadError ?: "Không thể tải dữ liệu", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { reloadToken++ }) { Text("Tải lại") }
                }
            }
            items(destinations, key = { it.title }) { destination ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(destination.title, style = MaterialTheme.typography.titleLarge)
                        Text(destination.description, style = MaterialTheme.typography.bodyMedium)
                        Text("${destination.count} mục", style = MaterialTheme.typography.labelLarge)
                        Button(onClick = destination.onClick) { Text("Mở") }
                    }
                }
            }
        }
    }
}
