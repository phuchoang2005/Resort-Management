package org.mobile.resort.staff.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import org.mobile.resort.staff.ui.model.StaffInvoiceLineItem

@Composable
fun InvoiceLineItemRow(
    item: StaffInvoiceLineItem,
    modifier: Modifier = Modifier,
) {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
    val (typeLabel, containerColor, contentColor) =
        when (item.type) {
            "ROOM" ->
                Triple(
                    "Tiền phòng",
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.onPrimaryContainer,
                )
            "SERVICE" ->
                Triple(
                    "Dịch vụ",
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.colorScheme.onSecondaryContainer,
                )
            else ->
                Triple(item.type, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
        }

    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            if (typeLabel != item.description)
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = containerColor,
                    contentColor = contentColor,
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "${formatter.format(item.amountVnd)} ₫",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
