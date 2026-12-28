package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.mobile.resort.services.data.CustomServiceRepository

@Composable
internal fun CustomServiceRequestsRoute(
    repository: CustomServiceRepository,
    bookingId: String?,
    checkedIn: Boolean,
    onBack: () -> Unit,
) {
    if (bookingId == null) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CustomServiceHeader(onBack)
            Text("Bạn chưa có kỳ lưu trú nào. Hãy đặt phòng để dùng dịch vụ theo yêu cầu.")
        }
        return
    }
    val vm: CustomServiceRequestsViewModel =
        viewModel(
            key = "custom-$bookingId-$checkedIn",
            factory =
                viewModelFactory {
                    initializer { CustomServiceRequestsViewModel(repository, bookingId, checkedIn) }
                },
        )
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(vm) { vm.refresh() }
    CustomServiceRequestsScreen(
        state,
        checkedIn,
        onBack,
        vm::refresh,
        vm::updateDescription,
        vm::updatePreferredDate,
        vm::updatePreferredTime,
        vm::updateParticipants,
        vm::submit,
        vm::accept,
        vm::decline,
    )
}
