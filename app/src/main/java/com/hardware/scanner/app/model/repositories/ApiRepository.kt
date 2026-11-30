package com.hardware.scanner.app.model.repositories

import com.hardware.scanner.app.model.entity.NfceReceipt

interface ApiRepository {
  suspend fun checkConnection(serverUrl: String): Boolean
  suspend fun sendQrCode(url: String, waitIndefinitely: Boolean): String
  suspend fun getReceipts(): List<NfceReceipt>
  suspend fun getItems(accessKey: String): NfceReceipt
}

