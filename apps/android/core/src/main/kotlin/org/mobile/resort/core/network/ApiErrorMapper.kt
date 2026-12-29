package org.mobile.resort.core.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class ApiException(val code: String, message: String) : Exception(message)

object ApiErrorMapper {
    fun parse(status: Int, body: String): ApiException {
        val error = runCatching { Json.parseToJsonElement(body).jsonObject["error"]?.jsonObject }.getOrNull()
        val code = runCatching { error?.get("code")?.jsonPrimitive?.content }.getOrNull() ?: "HTTP_$status"
        val message = runCatching { error?.get("message")?.jsonPrimitive?.content }.getOrNull() ?: "Yêu cầu thất bại."
        return ApiException(code, message)
    }

    fun display(error: Throwable): String =
        when (error) {
            is ApiException ->
                when (error.code) {
                    "VALIDATION_ERROR" -> "${error.message}. Hãy kiểm tra lại các ô đã nhập."
                    "INVALID_STATE" -> "Không thể lưu do xung đột: ${error.message}"
                    "UNAUTHENTICATED" -> "Phiên đăng nhập đã hết hạn."
                    "FORBIDDEN" -> "Bạn không có quyền quản trị."
                    else -> error.message ?: "Yêu cầu thất bại."
                }
            else -> error.message ?: "Không thể kết nối máy chủ."
        }
}
