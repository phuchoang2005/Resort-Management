package org.mobile.resort.admin.data

import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import org.mobile.resort.core.network.ApiClientFactory
import org.mobile.resort.core.network.ApiErrorMapper
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.core.network.dto.AdminListDto
import org.mobile.resort.core.network.dto.AdminPlaceDto
import org.mobile.resort.core.network.dto.AdminRoomDto
import org.mobile.resort.core.network.dto.AdminServiceDto
import org.mobile.resort.core.network.dto.AdminServiceSlotDto
import org.mobile.resort.core.network.dto.CreateStaffAccountDto
import org.mobile.resort.core.network.dto.RoomInputDto
import org.mobile.resort.core.network.dto.RoomTypeDto
import org.mobile.resort.core.network.dto.RoomTypeInputDto
import org.mobile.resort.core.network.dto.ServiceInputDto
import org.mobile.resort.core.network.dto.ServiceSlotInputDto
import org.mobile.resort.core.network.dto.StaffAccountDto
import org.mobile.resort.core.network.dto.UpdateStaffAccountDto
import org.mobile.resort.core.session.Session
import org.mobile.resort.core.session.SessionManager

class LiveAdminRepository(private val session: SessionManager) : AdminRepository {
    private suspend fun request(path: String, method: String = "GET", payload: JsonObject? = null): JsonObject {
        val current = session.session.value
        val token = current?.accessToken ?: throw ApiException("UNAUTHENTICATED", "Chưa đăng nhập")
        val url = "${ApiClientFactory.baseUrl}/$path"
        return when (method) {
            "POST" ->
                ApiClientFactory.client.post(url) {
                    header("Authorization", "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(payload.toString())
                }
            "PATCH" ->
                ApiClientFactory.client.patch(url) {
                    header("Authorization", "Bearer $token")
                    contentType(ContentType.Application.Json)
                    setBody(payload.toString())
                }
            else -> ApiClientFactory.client.get(url) { header("Authorization", "Bearer $token") }
        }.jsonOrThrow(current)
    }

    private suspend fun uploadPhoto(path: String, jpeg: ByteArray) {
        val current = session.session.value
        val token = current?.accessToken ?: throw ApiException("UNAUTHENTICATED", "Chưa đăng nhập")
        ApiClientFactory.client
            .post("${ApiClientFactory.baseUrl}/admin/$path/photo") {
                header("Authorization", "Bearer $token")
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append(
                                "file",
                                jpeg,
                                Headers.build {
                                    append(HttpHeaders.ContentType, "image/jpeg")
                                    append(HttpHeaders.ContentDisposition, "filename=\"photo.jpg\"")
                                },
                            )
                        }
                    )
                )
            }
            .jsonOrThrow(current)
    }

    private suspend fun HttpResponse.jsonOrThrow(current: Session): JsonObject {
        val body = bodyAsText()
        if (status.value == 401) session.logoutIfCurrent(current)
        if (status.value !in 200..299) throw ApiErrorMapper.parse(status.value, body)
        return Json.parseToJsonElement(body).jsonObject
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private suspend inline fun <reified T> list(path: String): List<T> =
        json.decodeFromJsonElement<AdminListDto<T>>(request(path)).items

    private suspend inline fun <reified I, reified O> save(path: String, id: String?, input: I): O {
        val payload = json.encodeToJsonElement(input).jsonObject
        val result =
            if (id == null) request("admin/$path", "POST", payload) else request("admin/$path/$id", "PATCH", payload)
        return json.decodeFromJsonElement<O>(result)
    }

    override suspend fun places(): List<AdminPlaceDto> = list("resort/places")

    override suspend fun roomTypes(): List<RoomTypeDto> = list("admin/room-types")

    override suspend fun rooms(): List<AdminRoomDto> = list("admin/rooms")

    override suspend fun services(): List<AdminServiceDto> = list("admin/services")

    override suspend fun serviceSlots(): List<AdminServiceSlotDto> = list("admin/service-slots")

    override suspend fun staff(): List<StaffAccountDto> = list("admin/staff")

    override suspend fun saveRoomType(id: String?, input: RoomTypeInputDto): RoomTypeDto = save("room-types", id, input)

    override suspend fun saveRoomTypePhoto(id: String, jpeg: ByteArray) = uploadPhoto("room-types/$id", jpeg)

    override suspend fun saveRoom(id: String?, input: RoomInputDto): AdminRoomDto = save("rooms", id, input)

    override suspend fun saveService(id: String?, input: ServiceInputDto): AdminServiceDto = save("services", id, input)

    override suspend fun saveServicePhoto(id: String, jpeg: ByteArray) = uploadPhoto("services/$id", jpeg)

    override suspend fun saveServiceSlot(id: String?, input: ServiceSlotInputDto): AdminServiceSlotDto =
        save("service-slots", id, input)

    override suspend fun createStaff(input: CreateStaffAccountDto): StaffAccountDto = save("staff", null, input)

    override suspend fun updateStaff(id: String, input: UpdateStaffAccountDto): StaffAccountDto =
        save("staff", id, input)
}
