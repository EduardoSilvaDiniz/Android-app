package com.local.framework.app.model.repositories

interface ApiRepository {
  suspend fun checkConnection(serverUrl: String): Boolean
  suspend fun sendQrCode(url: String, waitIndefinitely: Boolean): String
}

