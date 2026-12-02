package com.hardware.scanner.app.model.repositories

import android.util.Log
import com.hardware.scanner.app.model.entity.NfceItem
import com.hardware.scanner.app.model.entity.NfceReceipt
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlin.collections.plus

class NfceRepositoryImpl(
    private val httpClient: HttpClient,
    private val serverConfigStore: ServerConfigStore
): NfceRepository {

    private val responseJson = Json {
        ignoreUnknownKeys = true
    }

    override suspend fun getReceipts(): List<NfceReceipt> {
        val response = httpClient.get(serverConfigStore.webhookUrl("nfce_receipts"))
        val responseText = response.bodyAsText()
        Log.i("ApiRepositoryImpl", "getReceipts response: $responseText")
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

    override suspend fun getItems(id: Long): NfceReceipt {
        val response = httpClient.get(serverConfigStore.webhookUrl("nfce_items")) {
            parameter("id", id)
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
}