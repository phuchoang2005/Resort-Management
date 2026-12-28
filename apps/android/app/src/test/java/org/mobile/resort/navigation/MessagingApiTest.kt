package org.mobile.resort.navigation

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.model.Role
import org.mobile.resort.core.session.Session
import org.mobile.resort.core.session.SessionManager

class MessagingApiTest {
    private val headers = headersOf(HttpHeaders.ContentType, "application/json")

    private fun session() =
        SessionManager().apply {
            onLogin(Session("staff-id", "Trung", Role.STAFF, "test-token"))
        }

    @Test
    fun sendsWithBearerAndStableKeyAndLoadsCursorPage() = runTest {
        val session = session()
        val engine = MockEngine { request ->
            assertEquals("Bearer test-token", request.headers[HttpHeaders.Authorization])
            when (request.url.encodedPath) {
                "/api/v1/conversations/c1/messages" ->
                    if (request.method.value == "POST") {
                        assertEquals("send-key", request.headers["Idempotency-Key"])
                        assertTrue(request.body.contentType?.toString().orEmpty().startsWith("application/json"))
                        respond(
                            """{"id":"m2","conversationId":"c1","seq":2,"senderId":"staff-id","body":"Xin chào","attachments":[],"createdAt":"2027-01-01T00:00:00Z"}""",
                            headers = headers,
                        )
                    } else {
                        assertEquals("1", request.url.parameters["afterSeq"])
                        respond(
                            """{"items":[{"id":"m2","conversationId":"c1","seq":2,"senderId":"staff-id","body":"Xin chào","attachments":[],"createdAt":"2027-01-01T00:00:00Z"}]}""",
                            headers = headers,
                        )
                    }
                else -> error("Unexpected path ${request.url.encodedPath}")
            }
        }
        val api = MessagingApi(session, HttpClient(engine), { "http://test/api/v1" })
        assertEquals(2, api.send("c1", "Xin chào", key = "send-key").seq)
        assertEquals("m2", api.messages("c1", afterSeq = 1).single().id)
    }

    @Test
    fun uploadsUsingSameIntentKeyAndClearsExpiredSession() = runTest {
        val session = session()
        var uploadCount = 0
        val engine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/conversations/c1/attachments" -> {
                    uploadCount++
                    assertEquals("upload-key", request.headers["Idempotency-Key"])
                    assertTrue(request.body.contentType?.toString().orEmpty().startsWith("multipart/form-data"))
                    respond("""{"id":"attachment-id","mimeType":"image/png","byteSize":3}""", headers = headers)
                }
                "/api/v1/conversations" ->
                    respond(
                        """{"error":{"code":"UNAUTHENTICATED","message":"Phiên hết hạn"}}""",
                        HttpStatusCode.Unauthorized,
                        headers,
                    )
                else -> error("Unexpected path ${request.url.encodedPath}")
            }
        }
        val api = MessagingApi(session, HttpClient(engine), { "http://test/api/v1" })
        assertEquals("attachment-id", api.upload("c1", byteArrayOf(1, 2, 3), "image/png", "photo", "upload-key").id)
        assertEquals("attachment-id", api.upload("c1", byteArrayOf(1, 2, 3), "image/png", "photo", "upload-key").id)
        assertEquals(2, uploadCount)
        runCatching { api.conversations() }
        assertNull(session.session.value)
    }
}
