package com.local.framework.app.model.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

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
