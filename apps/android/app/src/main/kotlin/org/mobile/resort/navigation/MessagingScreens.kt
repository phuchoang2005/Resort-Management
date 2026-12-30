package org.mobile.resort.navigation

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.mobile.resort.core.model.Role
import org.mobile.resort.core.ui.BackButton

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun MessagingInbox(
    api: MessagingApi,
    userId: String,
    role: Role?,
    onOpenThread: (String) -> Unit,
    onBack: () -> Unit,
    initialBookingId: String? = null,
) {
    val scope = rememberCoroutineScope()
    var stays by remember { mutableStateOf<List<ChatStay>>(emptyList()) }
    var selectedStay by remember(initialBookingId) { mutableStateOf(initialBookingId) }
    var contacts by remember { mutableStateOf<List<MessageContact>>(emptyList()) }
    var conversations by remember { mutableStateOf<List<ConversationPreview>>(emptyList()) }
    var peerNames by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var opening by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(api) {
        loading = true
        try {
            stays = api.stays()
            if (selectedStay == null && role == Role.GUEST) selectedStay = stays.firstOrNull()?.id
        } catch (cause: CancellationException) {
            throw cause
        } catch (cause: Exception) {
            error = cause.message ?: "Không thể tải kỳ ở"
        }
        try {
            conversations = api.conversations()
        } catch (cause: CancellationException) {
            throw cause
        } catch (cause: Exception) {
            error = cause.message ?: "Không thể tải hội thoại"
        }
        loading = false
    }
    LaunchedEffect(api, selectedStay) {
        contacts = emptyList()
        try {
            contacts =
                if (selectedStay != null) api.contacts(selectedStay)
                else if (role != Role.GUEST) api.contacts() else emptyList()
        } catch (cause: CancellationException) {
            throw cause
        } catch (cause: Exception) {
            contacts = emptyList()
            if (stays.isNotEmpty()) error = cause.message
        }
    }
    val bookingIds = conversations.map { it.bookingId }.toSet()
    LaunchedEffect(api, bookingIds) {
        bookingIds.forEach { bookingId ->
            try {
                peerNames += api.contacts(bookingId).associate { it.id to it.fullName }
            } catch (cause: CancellationException) {
                throw cause
            } catch (_: Exception) {
                // Contacts of a finished stay are closed, the generic title stays
            }
        }
    }
    LaunchedEffect(api) {
        while (isActive) {
            try {
                api.live(
                    onConnected = { conversations = api.conversations() },
                    onMessage = { conversations = api.conversations() },
                )
            } catch (cause: CancellationException) {
                throw cause
            } catch (_: Exception) {
                delay(2000)
            }
        }
    }
    Scaffold(topBar = { TopAppBar(title = { Text("Tin nhắn") }, navigationIcon = { BackButton(onBack) }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { if (loading) CircularProgressIndicator() }
            item { error?.let { Text(it, color = MaterialTheme.colorScheme.error) } }
            item { Text("Hội thoại", style = MaterialTheme.typography.titleLarge) }
            if (!loading && error == null && conversations.isEmpty()) item { Text("Chưa có hội thoại nào.") }
            items(conversations, key = { it.id }) { conversation ->
                val peerId = conversation.memberIds.firstOrNull { it != userId }.orEmpty()
                val label = peerNames[peerId] ?: "Hội thoại đã kết thúc"
                Card(onClick = { onOpenThread(conversation.id) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(label, style = MaterialTheme.typography.titleMedium)
                        Text("${conversation.lastSeq} tin nhắn", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item { Text("Danh bạ", style = MaterialTheme.typography.titleLarge) }
            if (role != Role.GUEST)
                item {
                    TextButton(onClick = { selectedStay = null }) {
                        Text(if (selectedStay == null) "✓ Nội bộ" else "Nội bộ")
                    }
                }
            if (stays.isNotEmpty()) {
                item { Text("Chọn kỳ ở", style = MaterialTheme.typography.labelLarge) }
                items(stays, key = { it.id }) { stay ->
                    TextButton(onClick = { selectedStay = stay.id }) {
                        Text(if (selectedStay == stay.id) "✓ ${stay.label}" else stay.label)
                    }
                }
            }
            items(contacts, key = { it.id }) { contact ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(contact.fullName, style = MaterialTheme.typography.titleMedium)
                            Text(roleLabel(contact.role), style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            enabled = opening == null,
                            onClick = {
                                opening = contact.id
                                scope.launch {
                                    try {
                                        onOpenThread(api.open(contact.id, selectedStay).id)
                                    } catch (cause: CancellationException) {
                                        throw cause
                                    } catch (cause: Exception) {
                                        error = cause.message ?: "Không thể mở hội thoại"
                                    } finally {
                                        opening = null
                                    }
                                }
                            },
                        ) {
                            Text("Nhắn")
                        }
                    }
                }
            }
        }
    }
}

private data class PendingMessage(
    val body: String?,
    val mediaUri: Uri?,
    val uploadKey: String,
    val sendKey: String,
    val attachmentId: String? = null,
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun MessagingThread(api: MessagingApi, conversationId: String, userId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var timeline by remember(conversationId) { mutableStateOf(MessageTimeline()) }
    val messages = timeline.messages
    var body by remember(conversationId) { mutableStateOf("") }
    var selectedMedia by remember(conversationId) { mutableStateOf<Uri?>(null) }
    var pending by remember(conversationId) { mutableStateOf<PendingMessage?>(null) }
    var sending by remember(conversationId) { mutableStateOf(false) }
    var loadingOld by remember(conversationId) { mutableStateOf(false) }
    var hasOlder by remember(conversationId) { mutableStateOf(true) }
    var error by remember(conversationId) { mutableStateOf<String?>(null) }
    var previewImage by remember(conversationId) { mutableStateOf<ByteArray?>(null) }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            selectedMedia = uri
            pending = null
        }
    val visualPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            selectedMedia = uri
            pending = null
        }
    val listState = rememberLazyListState()
    var peerName by remember(conversationId) { mutableStateOf("Hội thoại") }
    LaunchedEffect(api, conversationId) {
        try {
            val conversation = api.conversations().firstOrNull { it.id == conversationId }
            api.contacts(conversation?.bookingId)
                .firstOrNull { it.id != userId && it.id in conversation?.memberIds.orEmpty() }
                ?.let { peerName = it.fullName }
        } catch (cause: CancellationException) {
            throw cause
        } catch (_: Exception) {
            /* The generic title stays */
        }
    }
    val newest = messages.lastOrNull()
    LaunchedEffect(newest?.id) {
        // Do not pull the reader away from older messages when the other side writes
        if (newest != null && (newest.senderId == userId || listState.firstVisibleItemIndex <= 1))
            listState.animateScrollToItem(0)
    }
    fun merge(incoming: List<ChatMessage>) {
        timeline = timeline.merge(incoming)
    }
    suspend fun catchUp() {
        if (timeline.contiguous == null) {
            timeline = timeline.withInitialPage(api.messages(conversationId))
            return
        }
        while (true) {
            val cursor = requireNotNull(timeline.contiguous)
            val page = api.messages(conversationId, afterSeq = cursor)
            merge(page)
            if (timeline.contiguous == cursor || page.size < 50) return
        }
    }
    LaunchedEffect(api, conversationId) {
        while (isActive) {
            try {
                api.live(
                    onConnected = {
                        catchUp()
                        error = null
                    },
                    onMessage = { event ->
                        if (event.conversationId == conversationId) {
                            merge(listOf(event))
                            if (timeline.hasGap) catchUp()
                        }
                    },
                )
            } catch (cause: CancellationException) {
                throw cause
            } catch (cause: Exception) {
                error = "Kết nối tức thì gián đoạn, đang thử lại."
                try {
                    catchUp()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    error = failure.message ?: "Không thể tải tin nhắn"
                }
            }
            delay(2000)
        }
    }
    fun loadOlder() {
        if (loadingOld || !hasOlder) return
        loadingOld = true
        scope.launch {
            try {
                val page = api.messages(conversationId, beforeSeq = timeline.messages.minOfOrNull { it.seq })
                merge(page)
                hasOlder = page.size == 50
                error = null
            } catch (cause: CancellationException) {
                throw cause
            } catch (cause: Exception) {
                error = cause.message ?: "Không thể tải tin cũ"
            } finally {
                loadingOld = false
            }
        }
    }
    fun send() {
        if (sending) return
        val intent =
            pending
                ?: PendingMessage(
                    body.trim().takeIf { it.isNotEmpty() },
                    selectedMedia,
                    UUID.randomUUID().toString(),
                    UUID.randomUUID().toString(),
                )
        if (intent.body == null && intent.mediaUri == null) return
        pending = intent
        sending = true
        scope.launch {
            try {
                val attachmentId =
                    intent.attachmentId
                        ?: intent.mediaUri?.let { uri ->
                            val pickedMime = context.contentResolver.getType(uri) ?: error("Không xác định loại tệp")
                            val mime =
                                when (pickedMime) {
                                    "audio/x-m4a" -> "audio/mp4"
                                    else -> pickedMime
                                }
                            if (mime !in listOf("image/jpeg", "image/png", "video/mp4", "audio/mp4", "audio/ogg"))
                                error("Định dạng tệp không hỗ trợ")
                            val maxMiB = if (mime == "video/mp4") 30 else 10
                            val bytes =
                                withContext(Dispatchers.IO) {
                                    context.contentResolver.openInputStream(uri)?.use {
                                        readBounded(it, maxMiB * 1024 * 1024)
                                    } ?: error("Không đọc được tệp")
                                }
                            val uploaded = api.upload(conversationId, bytes, mime, "attachment", intent.uploadKey)
                            pending = intent.copy(attachmentId = uploaded.id)
                            uploaded.id
                        }
                merge(listOf(api.send(conversationId, intent.body, attachmentId, intent.sendKey)))
                pending = null
                selectedMedia = null
                body = ""
                error = null
            } catch (cause: CancellationException) {
                throw cause
            } catch (cause: Exception) {
                error = cause.message ?: "Không thể gửi tin. Bấm gửi lại để thử tiếp."
            } finally {
                sending = false
            }
        }
    }
    fun openAttachment(attachment: MessageAttachment) {
        scope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) { api.download(conversationId, attachment.id) }
                if (attachment.mimeType.startsWith("image/")) {
                    previewImage = bytes
                    return@launch
                }
                val ext = if (attachment.mimeType == "audio/ogg") "ogg" else "mp4"
                val file = File(context.cacheDir, "chat-${attachment.id}.$ext")
                withContext(Dispatchers.IO) { file.writeBytes(bytes) }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.chatfiles", file)
                val view =
                    Intent(Intent.ACTION_VIEW)
                        .setDataAndType(uri, attachment.mimeType)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                context.startActivity(view)
            } catch (cause: ActivityNotFoundException) {
                error = "Thiết bị chưa có ứng dụng mở tệp này"
            } catch (cause: Exception) {
                error = cause.message ?: "Không thể mở tệp"
            }
        }
    }
    previewImage?.let { bytes ->
        AlertDialog(
            onDismissRequest = { previewImage = null },
            confirmButton = { TextButton(onClick = { previewImage = null }) { Text("Đóng") } },
            text = {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let { bitmap ->
                    Image(bitmap.asImageBitmap(), contentDescription = "Ảnh đính kèm")
                }
            },
        )
    }
    Scaffold(topBar = { TopAppBar(title = { Text(peerName) }, navigationIcon = { BackButton(onBack) }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().padding(12.dp)) {
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                state = listState,
                reverseLayout = true,
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
            ) {
                items(messages.asReversed(), key = { it.id }) { message ->
                    ChatBubble(message, isMine = message.senderId == userId, onOpenAttachment = ::openAttachment)
                }
                if (messages.isNotEmpty() && hasOlder)
                    item {
                        TextButton(onClick = { loadOlder() }, enabled = !loadingOld) {
                            Text(if (loadingOld) "Đang tải..." else "Tải tin cũ")
                        }
                    }
            }
            selectedMedia?.let { Text("Đã chọn: ${context.contentResolver.getType(it) ?: "tệp"}") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = {
                        visualPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    }
                ) {
                    Text("Ảnh / video")
                }
                TextButton(onClick = { picker.launch(arrayOf("audio/mp4", "audio/x-m4a", "audio/ogg")) }) {
                    Text("Âm thanh")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = body,
                    onValueChange = {
                        body = it.take(500)
                        pending = null
                    },
                    label = { Text("Tin nhắn") },
                    modifier = Modifier.weight(1f),
                    maxLines = 3,
                )
                Button(
                    onClick = { send() },
                    enabled = !sending && (body.isNotBlank() || selectedMedia != null || pending != null),
                ) {
                    Text(if (pending != null && error != null) "Gửi lại" else "Gửi")
                }
            }
            if (sending) {
                Spacer(Modifier.height(4.dp))
                CircularProgressIndicator()
            }
        }
    }
}

private fun roleLabel(role: String) =
    when (role) {
        "GUEST" -> "Khách"
        "ADMIN" -> "Quản trị"
        else -> "Nhân viên"
    }

private fun readBounded(input: java.io.InputStream, maxBytes: Int): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        if (output.size() + count > maxBytes) error("Tệp vượt quá ${maxBytes / 1024 / 1024} MiB")
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}
