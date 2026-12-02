package com.local.framework.app.model.repositories

import com.local.framework.app.model.entity.NfceReceipt

interface NfceRepository {
  suspend fun getReceipts(): List<NfceReceipt>
  suspend fun getItems(id: Long): NfceReceipt
}