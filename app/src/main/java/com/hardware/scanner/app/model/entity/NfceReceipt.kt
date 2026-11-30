package com.hardware.scanner.app.model.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class NfceReceipt(
  val id: Long = 0,
  @SerialName("access_key") val accessKey: String = "",
  @SerialName("issuer_name") val issuerName: String? = null,
  @SerialName("issuer_cnpj") val issuerCnpj: String? = null,
  @SerialName("issuer_address") val issuerAddress: String? = null,
  @SerialName("invoice_number") val invoiceNumber: String? = null,
  val series: String? = null,
  @SerialName("issued_at") val issuedAt: String? = null,
  @SerialName("total_items") val totalItems: Int = 0,
  val totals: JsonElement? = null,
  val items: List<NfceItem> = emptyList()
)

@Serializable
data class NfceItem(
  val id: Long = 0,
  @SerialName("nfce_receipt_id") val receiptId: Long = 0,
  val name: String,
  @SerialName("product_code") val productCode: String? = null,
  val quantity: JsonElement? = null,
  val unit: String? = null,
  @SerialName("unit_price") val unitPrice: JsonElement? = null,
  @SerialName("line_total") val lineTotal: JsonElement? = null
)
