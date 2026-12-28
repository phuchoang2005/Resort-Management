package org.mobile.resort.explore

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.EmptyView
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.ErrorView
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.LoadingView
import org.mobile.resort.core.ui.UiState

internal fun LazyListScope.placeItems(
    places: UiState<List<PlaceDto>>,
    category: String?,
    onSelectCategory: (String?) -> Unit,
    onRetry: () -> Unit,
    onOpenPlace: (String) -> Unit,
) {
    when (places) {
        Loading -> item { LoadingView(Modifier.height(120.dp)) }
        Empty -> item { EmptyView("Chưa có địa điểm nào", Modifier.height(80.dp)) }
        is Error -> item { ErrorView(places, onRetry) }
        is Content -> {
            item {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val labels = places.data.map { categoryLabel(it.category) }.distinct()
                    (listOf<String?>(null) + labels).forEach { label ->
                        FilterChip(
                            selected = category == label,
                            onClick = { onSelectCategory(label) },
                            label = { Text(label ?: "Tất cả") },
                        )
                    }
                }
            }
            items(filterPlaces(places.data, category), key = { it.id }) { place ->
                ListItem(
                    headlineContent = { Text(place.name) },
                    supportingContent = {
                        Column {
                            Text(place.openingHours)
                            Text(place.address)
                        }
                    },
                    modifier = Modifier.clickable { onOpenPlace(place.id) },
                )
            }
        }
    }
}
