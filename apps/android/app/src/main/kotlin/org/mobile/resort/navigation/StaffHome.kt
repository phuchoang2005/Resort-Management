package org.mobile.resort.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.mobile.resort.R
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.data.StaffRepository

private val staffTabs =
    listOf(
        "Hôm nay" to R.drawable.ic_calendar_today,
        "Công việc" to R.drawable.ic_task_alt,
        "Phòng" to R.drawable.ic_bed,
    )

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
    var reloadToken by remember { mutableIntStateOf(0) }
    // Each section fails alone, so one missing API does not hide the rest
    var failed by remember { mutableStateOf(emptySet<String>()) }
    LaunchedEffect(repository, reloadToken) {
        failed = buildSet {
            if (repository.loadBookings().isFailure) add("Đặt phòng")
            if (repository.loadRooms().isFailure) add("Trạng thái phòng")
            if (repository.loadRequests().isFailure) add("Yêu cầu")
            if (repository.loadServiceBookings().isFailure) add("Dịch vụ")
            if (repository.loadCustomServiceRequests().isFailure) add("Dịch vụ riêng")
        }
    }
    val bookings by repository.bookings.collectAsStateWithLifecycle()
    val services by repository.serviceBookings.collectAsStateWithLifecycle()
    val customServices by repository.customServiceRequests.collectAsStateWithLifecycle()
    val requests by repository.requests.collectAsStateWithLifecycle()
    val rooms by repository.rooms.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val stats =
        when (selectedTab) {
            0 ->
                listOf(
                    "Chờ nhận phòng" to bookings.count { it.status == BookingStatus.CONFIRMED },
                    "Đang ở" to bookings.count { it.status == BookingStatus.CHECKED_IN },
                )
            2 ->
                listOf(
                    "Phòng trống" to rooms.count { it.status == RoomStatus.AVAILABLE },
                    "Cần dọn" to rooms.count { it.status == RoomStatus.DIRTY },
                )
            else -> emptyList()
        }
    val messages =
        StaffDestination("Tin nhắn", "Trao đổi với khách và đồng nghiệp", null, R.drawable.ic_chat, onMessaging)
    val destinations =
        when (selectedTab) {
            0 ->
                listOf(
                    StaffDestination(
                        "Đặt phòng",
                        "Check-in, hóa đơn và check-out",
                        bookings.size,
                        R.drawable.ic_calendar_today,
                        onBookings,
                    ),
                    messages,
                )
            1 ->
                listOf(
                    StaffDestination(
                        "Yêu cầu",
                        "Tiếp nhận và hoàn tất yêu cầu",
                        requests.size,
                        R.drawable.ic_support_agent,
                        onRequests,
                    ),
                    StaffDestination(
                        "Dịch vụ",
                        "Xử lý lượt đặt dịch vụ",
                        services.size,
                        R.drawable.ic_room_service,
                        onServices,
                    ),
                    StaffDestination(
                        "Dịch vụ riêng",
                        "Báo giá và từ chối yêu cầu tùy chỉnh",
                        customServices.size,
                        R.drawable.ic_task_alt,
                        onCustomServices,
                    ),
                )
            else ->
                listOf(
                    StaffDestination(
                        "Trạng thái phòng",
                        "Bảo trì và yêu cầu dọn phòng",
                        rooms.size,
                        R.drawable.ic_bed,
                        onRooms,
                    )
                )
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(staffTabs[selectedTab].first) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(painterResource(R.drawable.ic_logout), contentDescription = "Đăng xuất")
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                staffTabs.forEachIndexed { index, (label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(painterResource(icon), contentDescription = null) },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (selectedTab == 0) item { Text("Xin chào, $fullName", style = MaterialTheme.typography.headlineSmall) }
            if (stats.isNotEmpty())
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        stats.forEach { (label, count) -> StaffStat(label, count, Modifier.weight(1f)) }
                    }
                }
            items(destinations, key = { it.title }) { destination ->
                StaffDestinationCard(destination, failed = destination.title in failed, onRetry = { reloadToken++ })
            }
        }
    }
}
