package org.mobile.resort.requests.ui

import java.io.IOException
import kotlinx.coroutines.CancellationException
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.requests.data.RequestValidationException

internal fun requestError(error: Exception): String =
    when (error) {
        is IOException -> "Không thể kết nối máy chủ. Hãy thử lại."
        is ApiException,
        is RequestValidationException -> error.message ?: "Không thể xử lý yêu cầu."
        else -> "Không thể xử lý yêu cầu. Hãy thử lại."
    }

internal suspend fun <T> loadResult(block: suspend () -> T): T? =
    try {
        block()
    } catch (error: CancellationException) {
        throw error
    } catch (_: Exception) {
        null
    }
