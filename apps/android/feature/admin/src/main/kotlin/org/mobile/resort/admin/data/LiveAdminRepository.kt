package org.mobile.resort.admin.data

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.core.network.ApiClientFactory
import org.mobile.resort.core.network.ApiErrorMapper
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.core.network.dto.AdminRoomDto
import org.mobile.resort.core.network.dto.RoomInputDto
import org.mobile.resort.core.network.dto.RoomTypeDto
import org.mobile.resort.core.network.dto.RoomTypeInputDto
import org.mobile.resort.core.session.SessionManager

class LiveAdminRepository(private val session: SessionManager) : AdminRepository by DefaultAdminRepository() {
    private suspend fun request(path: String, method: String = "GET", payload: JsonObject? = null): JsonObject {
        val token = session.session.value?.accessToken ?: throw ApiException("UNAUTHENTICATED", "Chưa đăng nhập")
        val url = "${ApiClientFactory.baseUrl}/admin/$path"
        val response = when (method) {
            "POST" -> ApiClientFactory.client.post(url) { header("Authorization", "Bearer $token"); contentType(ContentType.Application.Json); setBody(payload.toString()) }
            "PATCH" -> ApiClientFactory.client.patch(url) { header("Authorization", "Bearer $token"); contentType(ContentType.Application.Json); setBody(payload.toString()) }
            else -> ApiClientFactory.client.get(url) { header("Authorization", "Bearer $token") }
        }
        val body = response.bodyAsText()
        if (response.status.value == 401) session.logout()
        if (response.status.value !in 200..299) throw ApiErrorMapper.parse(response.status.value, body)
        return Json.parseToJsonElement(body).jsonObject
    }

    override suspend fun liveRoomTypes(): List<RoomTypeDto> = request("room-types").getValue("items").jsonArray.map { it.jsonObject.roomType() }
    override suspend fun liveRooms(): List<AdminRoomDto> = request("rooms").getValue("items").jsonArray.map { it.jsonObject.room() }
    override suspend fun liveSaveRoomType(id: String?, input: RoomTypeInputDto): RoomTypeDto {
        val payload = buildJsonObject {
            put("name", input.name); put("description", input.description); put("capacity", input.capacity)
            put("nightlyPriceVnd", input.nightlyPriceVnd); put("active", input.active)
        }
        return request("room-types${id?.let { "/$it" } ?: ""}", if (id == null) "POST" else "PATCH", payload).roomType()
    }
    override suspend fun liveSaveRoom(id: String?, input: RoomInputDto): AdminRoomDto {
        val payload = buildJsonObject {
            put("number", input.number); put("roomTypeId", input.roomTypeId)
            put("status", input.status.name); put("active", input.active)
        }
        return request("rooms${id?.let { "/$it" } ?: ""}", if (id == null) "POST" else "PATCH", payload).room()
    }

    private fun JsonObject.roomType() = RoomTypeDto(
        getValue("id").jsonPrimitive.content, getValue("name").jsonPrimitive.content,
        get("description")?.let { if (it.jsonPrimitive.content == "null") null else it.jsonPrimitive.content },
        getValue("capacity").jsonPrimitive.content.toInt(), getValue("nightlyPriceVnd").jsonPrimitive.content.toLong(),
        getValue("active").jsonPrimitive.content.toBoolean(),
    )
    private fun JsonObject.room() = AdminRoomDto(
        getValue("id").jsonPrimitive.content, getValue("number").jsonPrimitive.content,
        getValue("roomTypeId").jsonPrimitive.content, RoomStatus.valueOf(getValue("status").jsonPrimitive.content),
        getValue("active").jsonPrimitive.content.toBoolean(),
    )
}
