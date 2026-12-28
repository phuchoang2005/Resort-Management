package org.mobile.resort.auth.data

import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.mobile.resort.core.model.Role
import org.mobile.resort.core.network.ApiClientFactory
import org.mobile.resort.core.network.ApiErrorMapper
import org.mobile.resort.core.session.Session

class AuthRepository {
    suspend fun login(email: String, password: String): Result<Session> = runCatching {
        val body =
            post(
                "login",
                buildJsonObject {
                    put("email", email.trim())
                    put("password", password)
                },
            )
        val json = Json.parseToJsonElement(body).jsonObject
        val user = json.getValue("user").jsonObject
        Session(
            user.getValue("id").jsonPrimitive.content,
            user.getValue("fullName").jsonPrimitive.content,
            Role.valueOf(user.getValue("role").jsonPrimitive.content),
            json.getValue("accessToken").jsonPrimitive.content,
        )
    }

    suspend fun register(fullName: String, email: String, password: String): Result<Unit> = runCatching {
        post(
            "register",
            buildJsonObject {
                put("fullName", fullName.trim())
                put("email", email.trim())
                put("password", password)
            },
        )
        Unit
    }

    private suspend fun post(path: String, json: JsonObject): String {
        val response =
            ApiClientFactory.client.post("${ApiClientFactory.baseUrl}/auth/$path") {
                contentType(ContentType.Application.Json)
                setBody(json.toString())
            }
        val body = response.bodyAsText()
        if (response.status.value !in 200..299) throw ApiErrorMapper.parse(response.status.value, body)
        return body
    }
}
