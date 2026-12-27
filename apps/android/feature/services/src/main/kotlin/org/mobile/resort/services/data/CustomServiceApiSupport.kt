package org.mobile.resort.services.data

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText

import kotlinx.serialization.json.Json
import org.mobile.resort.core.network.ApiErrorMapper
import org.mobile.resort.core.network.ApiException

internal fun HttpRequestBuilder.authorize(token: String?) {
    if (token.isNullOrBlank()) throw ApiException("UNAUTHENTICATED", "Chưa đăng nhập")
    header("Authorization", "Bearer $token")
}

internal suspend inline fun <reified T> HttpResponse.decode(onUnauthorized: () -> Unit): T {
    val raw = bodyAsText()
    if (status.value == 401) onUnauthorized()
    if (status.value !in 200..299) throw ApiErrorMapper.parse(status.value, raw)
    return Json { ignoreUnknownKeys = true }.decodeFromString(raw)
}
