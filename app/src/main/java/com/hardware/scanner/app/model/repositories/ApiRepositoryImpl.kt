package com.hardware.scanner.app.model.repositories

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
        val response = httpClient.get("${normalizeUrl(serverUrl)}/healthz/readiness")
        if (response.status.value !in 200..299) return false

        return responseJson.decodeFromString<HealthResponse>(response.bodyAsText()).status == "ok"
    }

    override suspend fun sendQrCode(url: String, waitIndefinitely: Boolean): String {
        val response = httpClient.post(webhookUrl("qrcode")) {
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

    override suspend fun getReceipts(): List<NfceReceipt> {
        val response = httpClient.get(webhookUrl("nfce_receipts"))
        val responseText = response.bodyAsText()
        if (response.status.value !in 200..299) {
            error("O n8n respondeu HTTP ${response.status.value}: ${responseText.ifBlank { "sem detalhes" }}")
        }

        val root = responseJson.parseToJsonElement(responseText)
        val rows = when (root) {
            is JsonArray -> root
            is JsonObject -> root["receipts"] ?: root["data"]
            else -> null
        } ?: error("A resposta do webhook de notas fiscais não contém uma lista.")

        val normalizedReceipts = JsonArray(receiptArray(rows).map(::normalizeReceiptKey))
        return responseJson.decodeFromJsonElement<List<NfceReceipt>>(normalizedReceipts)
    }

    override suspend fun getItems(accessKey: String): NfceReceipt {
        val response = httpClient.get(webhookUrl("nfce_items")) {
            parameter("access_key", accessKey)
        }
        val responseText = response.bodyAsText()
        if (response.status.value !in 200..299) {
            error("O n8n respondeu HTTP ${response.status.value}: ${responseText.ifBlank { "sem detalhes" }}")
        }

        val root = responseJson.parseToJsonElement(responseText)
        val rootObject = root as? JsonObject
            ?: error("A resposta do webhook não contém uma nota fiscal.")
        val receiptValue = rootObject["receipt"] ?: rootObject["data"] ?: root
        val receiptObject = receiptValue as? JsonObject
            ?: error("A resposta do webhook não contém os dados da nota fiscal.")
        val receipt =
            responseJson.decodeFromJsonElement<NfceReceipt>(normalizeReceiptKey(receiptObject))
        val itemsValue = rootObject["items"] ?: receiptObject["items"]
        val items = when (itemsValue) {
            is JsonArray -> responseJson.decodeFromJsonElement<List<NfceItem>>(itemsValue)
            null -> emptyList()
            else -> error("A lista de itens da nota fiscal está em formato inválido.")
        }
        return receipt.copy(items = items)
    }

    private fun receiptArray(element: JsonElement): JsonArray = when (element) {
        is JsonArray -> element
        is JsonObject -> (element["receipts"] ?: element["data"]) as? JsonArray
            ?: error("A resposta do webhook não contém uma lista de notas fiscais.")

        else -> error("A resposta do webhook não contém uma lista de notas fiscais.")
    }

    private fun normalizeReceiptKey(element: JsonElement): JsonElement {
        val receipt = element as? JsonObject ?: return element
        val accessKey = receipt["access_key"]
            ?: receipt["chave_acesso"]
            ?: receipt["accessKey"]
            ?: return receipt
        return JsonObject(receipt + ("access_key" to accessKey))
    }

    private fun webhookUrl(path: String): String {
        val configuredUrl = serverConfigStore.getServerUrl()
            ?: error("Servidor não configurado")
        return "${normalizeUrl(configuredUrl)}/webhook/$path"
    }

    private fun serverUrl(path: String): String {
        val configuredUrl = serverConfigStore.getServerUrl()
            ?: error("Servidor não configurado")
        return "${normalizeUrl(configuredUrl)}/$path"
    }

    private fun normalizeUrl(url: String): String {
        val trimmedUrl = url.trim().removeSuffix("/")
        return if (trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://")) {
            trimmedUrl
        } else {
            "http://$trimmedUrl"
        }
    }

    private companion object {
        const val QR_RESPONSE_TIMEOUT_MS = 30_000L
    }
}