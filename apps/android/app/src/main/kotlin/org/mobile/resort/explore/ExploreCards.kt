package org.mobile.resort.explore

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.core.R
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.network.dto.RoomTypeDto
import org.mobile.resort.core.ui.CatalogPhoto
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.EmptyView
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.ErrorView
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.LoadingView
import org.mobile.resort.core.ui.UiState
import org.mobile.resort.core.ui.roomPhoto
import org.mobile.resort.core.util.formatVnd

@Composable
internal fun ExploreHero(name: String) {
    Box(Modifier.fillMaxWidth().height(200.dp).clip(MaterialTheme.shapes.extraLarge)) {
        Image(
            painterResource(R.drawable.resort_hero),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        val scrim = MaterialTheme.colorScheme.scrim
        val gradient =
            Brush.verticalGradient(
                0f to scrim.copy(alpha = 0f),
                0.5f to scrim.copy(alpha = 0.6f),
                1f to scrim.copy(alpha = 0.8f),
            )
        Box(Modifier.matchParentSize().background(gradient))
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            val color = MaterialTheme.colorScheme.surfaceContainerLowest
            Text("Xin chào, $name", style = MaterialTheme.typography.headlineSmall, color = color)
            Text("Chúc bạn một kỳ nghỉ thư thái.", style = MaterialTheme.typography.bodyLarge, color = color)
        }
    }
}

@Composable
internal fun StayCard(stay: BookingSummary, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                if (stay.status == BookingStatus.CHECKED_IN) "Đang lưu trú" else "Đã xác nhận",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text("Đơn ${shortCode(stay.code)}", style = MaterialTheme.typography.titleMedium)
            Text("${formatDate(stay.checkIn)} – ${formatDate(stay.checkOut)}")
        }
    }
}

@Composable
internal fun RoomTypeRow(roomTypes: UiState<List<RoomTypeDto>>, onRetry: () -> Unit, onClick: () -> Unit) {
    when (roomTypes) {
        Loading -> LoadingView(Modifier.height(120.dp))
        Empty -> EmptyView("Chưa có loại phòng nào", Modifier.height(80.dp))
        is Error -> ErrorView(roomTypes, onRetry)
        is Content ->
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(roomTypes.data, key = { it.id }) { RoomTypeCard(it, onClick) }
            }
    }
}

@Composable
private fun RoomTypeCard(roomType: RoomTypeDto, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.width(220.dp)) {
        CatalogPhoto(
            roomType.photo,
            roomPhoto(roomType.name),
            Modifier.fillMaxWidth().height(120.dp),
        )
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                roomType.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text("Tối đa ${roomType.capacity} khách", style = MaterialTheme.typography.bodyMedium)
            Text("${formatVnd(roomType.nightlyPriceVnd)} / đêm", style = MaterialTheme.typography.titleSmall)
        }
    }
}
