package org.mobile.resort.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

private fun sentTime(value: String) =
    OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh")).format(timeFormat)

@Composable
internal fun ChatBubble(message: ChatMessage, isMine: Boolean, onOpenAttachment: (MessageAttachment) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = if (isMine) colors.primary else colors.surfaceContainerHighest,
            contentColor = if (isMine) colors.onPrimary else colors.onSurface,
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                message.body?.let { Text(it) }
                message.attachments.forEach { attachment ->
                    TextButton(
                        onClick = { onOpenAttachment(attachment) },
                        colors = ButtonDefaults.textButtonColors(contentColor = LocalContentColor.current),
                    ) {
                        Text("Mở ${attachment.label()} (${attachment.byteSize / 1024} KB)")
                    }
                }
                Text(
                    sentTime(message.createdAt),
                    Modifier.align(Alignment.End),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

private fun MessageAttachment.label() =
    when (mimeType.substringBefore('/')) {
        "image" -> "ảnh"
        "video" -> "video"
        else -> "âm thanh"
    }
