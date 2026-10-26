package org.mobile.resort.staff.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.mobile.resort.staff.data.DefaultStaffRepository
import org.mobile.resort.staff.data.StaffRepository

sealed interface StaffDestination {
    data object Home : StaffDestination
    data class CheckIn(val bookingId: String) : StaffDestination
    data class Invoice(val bookingId: String) : StaffDestination
    data class CheckOut(val bookingId: String) : StaffDestination
}

/**
 * Root Composable điều phối toàn bộ luồng giao diện của Nhân viên (Staff).
 * Bao gồm StaffHomeScreen (4 tab: Đặt phòng, Buồng phòng, Dịch vụ, Yêu cầu)
 * cùng các màn hình chi tiết: Check-in, Hóa đơn thanh toán, và Check-out.
 */
@Composable
fun StaffRootScreen(
    repository: StaffRepository = remember { DefaultStaffRepository() },
    modifier: Modifier = Modifier
) {
    var destination by remember { mutableStateOf<StaffDestination>(StaffDestination.Home) }

    when (val dest = destination) {
        is StaffDestination.Home -> {
            StaffHomeScreen(
                repository = repository,
                onNavigateToCheckIn = { bookingId ->
                    destination = StaffDestination.CheckIn(bookingId)
                },
                onNavigateToInvoice = { bookingId ->
                    destination = StaffDestination.Invoice(bookingId)
                },
                modifier = modifier
            )
        }
        is StaffDestination.CheckIn -> {
            BackHandler { destination = StaffDestination.Home }
            val viewModel = remember(dest.bookingId) {
                CheckInViewModel(dest.bookingId, repository)
            }
            CheckInRoute(
                viewModel = viewModel,
                onNavigateBack = { destination = StaffDestination.Home },
                onNavigateToInvoice = { bookingId ->
                    destination = StaffDestination.Invoice(bookingId)
                },
                modifier = modifier
            )
        }
        is StaffDestination.Invoice -> {
            BackHandler { destination = StaffDestination.Home }
            val viewModel = remember(dest.bookingId) {
                InvoiceViewModel(dest.bookingId, repository)
            }
            InvoiceRoute(
                viewModel = viewModel,
                onNavigateBack = { destination = StaffDestination.Home },
                modifier = modifier
            )
        }
        is StaffDestination.CheckOut -> {
            BackHandler { destination = StaffDestination.Home }
            val viewModel = remember(dest.bookingId) {
                CheckOutViewModel(dest.bookingId, repository)
            }
            CheckOutRoute(
                viewModel = viewModel,
                onNavigateBack = { destination = StaffDestination.Home },
                modifier = modifier
            )
        }
    }
}
