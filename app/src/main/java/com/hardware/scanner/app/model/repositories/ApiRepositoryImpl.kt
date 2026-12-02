package com.hardware.scanner.app.model.repositories

import android.util.Log
import com.hardware.scanner.app.model.entity.NfceItem
import com.hardware.scanner.app.model.entity.NfceReceipt
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

@Serializable
private data class QrCodeRequest(
    val url: String,
    @SerialName("wait_indefinitely") val waitIndefinitely: Boolean
)

@Serializable
private data class HealthResponse(val status: String)

class ApiRepositoryImpl(
    private val httpClient: HttpClient,
    private val serverConfigStore: ServerConfigStore
) : ApiRepository {

    private val responseJson = Json {
        ignoreUnknownKeys = true
    }

    override suspend fun checkConnection(serverUrl: String): Boolean {
        val response = httpClient.get(serverConfigStore.getUrlHealth())
        return response.status.value in 200..299 && responseJson.decodeFromString<HealthResponse>(response.bodyAsText()).status == "ok"
    }

    override suspend fun sendQrCode(url: String, waitIndefinitely: Boolean): String {
        val response = httpClient.post(serverConfigStore.webhookUrl("qrcode")) {
            contentType(ContentType.Application.Json)
            timeout {
                requestTimeoutMillis = if (waitIndefinitely) 0 else QR_RESPONSE_TIMEOUT_MS
                socketTimeoutMillis = if (waitIndefinitely) 0 else QR_RESPONSE_TIMEOUT_MS
            }
            setBody(QrCodeRequest(url = url, waitIndefinitely = waitIndefinitely))
        }
        val responseText = response.bodyAsText()
        if (response.status.value !in 200..299) {
            error("O n8n respondeu HTTP ${response.status.value}: ${responseText.ifBlank { "sem detalhes" }}")
        }
        return responseText.ifBlank { "O servidor respondeu sem conteúdo." }
    }

    private companion object {
        const val QR_RESPONSE_TIMEOUT_MS = 30_000L
    }
}