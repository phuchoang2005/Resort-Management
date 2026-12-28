package org.mobile.resort.navigation

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.websocket.Frame
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.mobile.resort.core.model.Role
import org.mobile.resort.core.network.ApiClientFactory
import org.mobile.resort.core.network.ApiErrorMapper
import org.mobile.resort.core.session.SessionManager

data class MessageContact(val id: String, val fullName: String, val role: String)

data class ConversationPreview(val id: String, val memberIds: List<String>, val bookingId: String?, val lastSeq: Int)

data class MessageAttachment(val id: String, val mimeType: String, val byteSize: Int)

data class ChatMessage(
    val id: String,
    val conversationId: String,
    val seq: Int,
    val senderId: String,
    val body: String?,
    val attachments: List<MessageAttachment>,
    val createdAt: String,
)

data class ChatStay(val id: String, val label: String)

class MessagingApi(
    private val session: SessionManager,
    private val client: HttpClient = ApiClientFactory.client,
    private val endpoint: () -> String = { ApiClientFactory.baseUrl },
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val socketClient = HttpClient(OkHttp) { install(WebSockets) }
    private val owner = session.session.value

    fun close() = socketClient.close()

    private fun checkAccount() {
        if (session.session.value != owner) throw CancellationException("Phiên đăng nhập đã thay đổi.")
    }

    private fun token(): String {
        checkAccount()
        return owner?.accessToken ?: error("Chưa đăng nhập")
    }

    private fun validateSession(status: Int) {
        if (status == 401 && owner != null) session.logoutIfCurrent(owner)
        checkAccount()
    }

    private suspend fun request(
        path: String,
        method: String = "GET",
        payload: JsonObject? = null,
        key: String? = null,
    ): JsonObject {
        val url = "${endpoint()}/$path"
        val accessToken = token()
        val response =
            when (method) {
                "POST" ->
                    client.post(url) {
                        header(HttpHeaders.Authorization, "Bearer $accessToken")
                        if (key != null) header("Idempotency-Key", key)
                        contentType(ContentType.Application.Json)
                        setBody(payload?.toString() ?: "{}")
                    }
                else -> client.get(url) { header(HttpHeaders.Authorization, "Bearer $accessToken") }
            }
        val text = response.bodyAsText()
        validateSession(response.status.value)
        if (response.status.value !in 200..299) throw ApiErrorMapper.parse(response.status.value, text)
        return json.parseToJsonElement(text).jsonObject
    }

    suspend fun contacts(bookingId: String? = null): List<MessageContact> =
        request("messaging/contacts${bookingId?.let { "?bookingId=$it" } ?: ""}").getValue("items").jsonArray.map { item
            ->
            item.jsonObject.let { MessageContact(it.text("id"), it.text("fullName"), it.text("role")) }
        }

    suspend fun stays(): List<ChatStay> {
        if (session.session.value?.role == Role.ADMIN) return emptyList()
        val path = if (session.session.value?.role == Role.GUEST) "bookings/mine" else "staff/bookings"
        return request(path)
            .getValue("items")
            .jsonArray
            .map { it.jsonObject }
            .filter { it.text("status") == "CHECKED_IN" }
            .map {
                ChatStay(
                    it.text("id"),
                    it.text("code") + (it.optional("roomNumber")?.let { room -> " · Phòng $room" } ?: ""),
                )
            }
    }

    suspend fun conversations(): List<ConversationPreview> =
        request("conversations").getValue("items").jsonArray.map { it.jsonObject.preview() }

    suspend fun open(peerId: String, bookingId: String?): ConversationPreview =
        request(
                "conversations",
                "POST",
                buildJsonObject {
                    put("peerId", peerId)
                    if (bookingId != null) put("bookingId", bookingId)
                },
            )
            .preview()

    suspend fun messages(conversationId: String, beforeSeq: Int? = null, afterSeq: Int? = null): List<ChatMessage> {
        val query =
            when {
                beforeSeq != null -> "?beforeSeq=$beforeSeq"
                afterSeq != null -> "?afterSeq=$afterSeq"
                else -> ""
            }
        return request("conversations/$conversationId/messages$query").getValue("items").jsonArray.map {
            it.jsonObject.message()
        }
    }

    suspend fun send(
        conversationId: String,
        body: String?,
        attachmentId: String? = null,
        key: String = UUID.randomUUID().toString(),
    ): ChatMessage =
        request(
                "conversations/$conversationId/messages",
                "POST",
                buildJsonObject {
                    if (!body.isNullOrBlank()) put("body", body)
                    if (attachmentId != null)
                        put(
                            "attachmentIds",
                            kotlinx.serialization.json.buildJsonArray {
                                add(kotlinx.serialization.json.JsonPrimitive(attachmentId))
                            },
                        )
                },
                key,
            )
            .message()

    suspend fun upload(
        conversationId: String,
        bytes: ByteArray,
        mimeType: String,
        name: String,
        key: String = UUID.randomUUID().toString(),
    ): MessageAttachment {
        val response =
            client.post("${endpoint()}/conversations/$conversationId/attachments") {
                header(HttpHeaders.Authorization, "Bearer ${token()}")
                header("Idempotency-Key", key)
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append(
                                "file",
                                bytes,
                                Headers.build {
                                    append(HttpHeaders.ContentType, mimeType)
                                    append(HttpHeaders.ContentDisposition, "filename=\"${name.replace("\"", "")}\"")
                                },
                            )
                        }
                    )
                )
            }
        val text = response.bodyAsText()
        validateSession(response.status.value)
        if (response.status.value !in 200..299) throw ApiErrorMapper.parse(response.status.value, text)
        return json.parseToJsonElement(text).jsonObject.attachment()
    }

    suspend fun download(conversationId: String, attachmentId: String): ByteArray {
        val response =
            client.get("${endpoint()}/conversations/$conversationId/attachments/$attachmentId/content") {
                header(HttpHeaders.Authorization, "Bearer ${token()}")
            }
        validateSession(response.status.value)
        if (response.status.value !in 200..299) throw ApiErrorMapper.parse(response.status.value, response.bodyAsText())
        return response.body<ByteArray>().also { checkAccount() }
    }

    suspend fun live(onConnected: suspend () -> Unit, onMessage: suspend (ChatMessage) -> Unit) {
        val accessToken = token()
        val socketUrl = endpoint().removeSuffix("/api/v1").replaceFirst("http", "ws") + "/ws/messages"
        socketClient.webSocket(
            urlString = socketUrl,
            request = { header(HttpHeaders.Authorization, "Bearer $accessToken") },
        ) {
            checkAccount()
            onConnected()
            for (frame in incoming) {
                checkAccount()
                if (frame is Frame.Text) {
                    val event = runCatching {
                        json.parseToJsonElement(frame.data.decodeToString()).jsonObject
                    }
                        .getOrNull()
                    if (event?.get("event")?.jsonPrimitive?.content == "message.created") {
                        event["data"]?.jsonObject?.message()?.let { onMessage(it) }
                    }
                }
            }
        }
    }

    private fun JsonObject.text(key: String) = getValue(key).jsonPrimitive.content

    private fun JsonObject.optional(key: String) = get(key)?.jsonPrimitive?.content?.takeUnless { it == "null" }

    private fun JsonObject.preview() =
        ConversationPreview(
            text("id"),
            getValue("memberIds").jsonArray.map { it.jsonPrimitive.content },
            optional("bookingId"),
            text("lastSeq").toInt(),
        )

    private fun JsonObject.attachment() = MessageAttachment(text("id"), text("mimeType"), text("byteSize").toInt())

    private fun JsonObject.message() =
        ChatMessage(
            text("id"),
            text("conversationId"),
            text("seq").toInt(),
            text("senderId"),
            optional("body"),
            getValue("attachments").jsonArray.map { it.jsonObject.attachment() },
            text("createdAt"),
        )
}
