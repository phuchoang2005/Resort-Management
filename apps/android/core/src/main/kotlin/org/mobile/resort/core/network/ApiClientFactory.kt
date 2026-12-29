package org.mobile.resort.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import java.io.IOException
import kotlinx.serialization.json.Json

object ApiClientFactory {
    @Volatile
    var baseUrl = "http://10.0.2.2:3000/api/v1"
        private set

    fun configure(url: String) {
        val normalized = url.trim().trimEnd('/')
        require(
            (normalized.startsWith("http://") || normalized.startsWith("https://")) && normalized.endsWith("/api/v1")
        ) {
            "API URL phải là http(s) và kết thúc bằng /api/v1"
        }
        baseUrl = normalized
    }

    val client: HttpClient by lazy {
        HttpClient(OkHttp) {
            engine {
                // Screens show the message as is, and OkHttp's own is English with the server address.
                addInterceptor { chain ->
                    try {
                        chain.proceed(chain.request())
                    } catch (e: IOException) {
                        throw IOException("Không kết nối được máy chủ. Hãy kiểm tra mạng.", e)
                    }
                }
            }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
    }
}
