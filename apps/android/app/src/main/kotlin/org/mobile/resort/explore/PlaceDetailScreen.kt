package org.mobile.resort.explore

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.EmptyView
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.ErrorView
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.LoadingView
import org.mobile.resort.core.ui.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceDetailScreen(places: UiState<List<PlaceDto>>, placeId: String, onRetry: () -> Unit, onBack: () -> Unit) {
    val place = (places as? Content)?.data?.find { it.id == placeId }
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(place?.name ?: "Địa điểm") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Quay lại") } },
            // AppShell already pads guest routes below the status bar
            windowInsets = WindowInsets(0),
        )
        when {
            place != null -> PlaceInfo(place)
            places is Loading -> LoadingView()
            places is Error -> ErrorView(places, onRetry)
            else -> EmptyView("Không tìm thấy địa điểm")
        }
    }
}

@Composable
private fun PlaceInfo(place: PlaceDto) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(place.description, style = MaterialTheme.typography.bodyLarge)
        Text("Giờ mở cửa: ${place.openingHours}")
        Text("Địa chỉ: ${place.address}")
        val latitude = place.latitude
        val longitude = place.longitude
        if (latitude != null && longitude != null) {
            Button(onClick = { openMap(context, "$latitude,$longitude", place.name) }, modifier = Modifier.fillMaxWidth()) {
                Text("Chỉ đường")
            }
        }
        OutlinedButton(onClick = { copyAddress(context, place.address) }, modifier = Modifier.fillMaxWidth()) {
            Text("Sao chép địa chỉ")
        }
    }
}

private fun openMap(context: Context, point: String, name: String) {
    val uri = "geo:$point?q=$point(${Uri.encode(name)})".toUri()
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Máy chưa có ứng dụng bản đồ", Toast.LENGTH_SHORT).show()
    }
}

private fun copyAddress(context: Context, address: String) {
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Địa chỉ", address))
    // Android 13+ shows its own confirmation
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Toast.makeText(context, "Đã sao chép địa chỉ", Toast.LENGTH_SHORT).show()
    }
}
