package com.hardware.scanner.app.model.repositories

import com.hardware.scanner.app.model.entity.NfceReceipt

interface NfceRepository {
    suspend fun getReceipts(): List<NfceReceipt>
    suspend fun getItems(id: Long): NfceReceipt
}