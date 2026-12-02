package com.hardware.scanner.app.view.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardware.scanner.app.model.entity.NfceItem
import com.hardware.scanner.app.model.entity.NfceReceipt
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NfceReceiptDetailsScreen(
  id: Long,
  onBackScreen: () -> Unit,
  viewModel: NfceReceiptDetailsViewModel = hiltViewModel()
) {
  LaunchedEffect(id) {
    viewModel.loadReceipt(id)
  }
  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text("DETALHES DA NOTA", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBackScreen) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background
        )
      )
    }
  ) { padding ->
    when {
      uiState.isLoading -> {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(padding),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          CircularProgressIndicator()
          Text("Buscando compras no n8n...", modifier = Modifier.padding(top = 12.dp))
        }
      }
      uiState.error != null -> {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Text(uiState.error, color = MaterialTheme.colorScheme.error)
          Text(
            "Verifique se o webhook GET /webhook/receipts?access_key=... retorna os itens.",
            modifier = Modifier.padding(top = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
      uiState.receipt != null -> {
        val receipt = uiState.receipt
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(padding),
          contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          item { ReceiptSummary(receipt) }
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(
                Icons.Default.Inventory2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
              )
              Text(
                "COMPRAS (${receipt.items.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
          if (receipt.items.isEmpty()) {
            item {
              Text(
                "O n8n não retornou itens para esta nota.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          } else {
            itemsIndexed(
              receipt.items,
              key = { index, item -> if (item.id != 0L) item.id else "$index-${item.name}" }
            ) { _, item ->
              ReceiptItemCard(item)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ReceiptSummary(receipt: NfceReceipt) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
      Text(
        receipt.issuerName?.takeIf(String::isNotBlank) ?: "Emitente não informado",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
      )
      Text("NFC-e ${receipt.invoiceNumber ?: "—"}  •  Série ${receipt.series ?: "—"}")
      receipt.issuedAt?.let { Text("Emissão: $it") }
      receipt.issuerCnpj?.let { Text("CNPJ: $it") }
      receipt.issuerAddress?.let { Text("Endereço: $it") }
      Spacer(Modifier.height(2.dp))
      HorizontalDivider()
      ReceiptInfoRow("Chave de acesso", receipt.accessKey)
      ReceiptInfoRow("Quantidade de itens", receipt.totalItems.toString())
      receipt.totals?.let { ReceiptInfoRow("Totais", it.displayText()) }
    }
  }
}

@Composable
private fun ReceiptInfoRow(label: String, value: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium)
  }
}

@Composable
private fun ReceiptItemCard(item: NfceItem) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
      Text(item.name, fontWeight = FontWeight.SemiBold)
      item.productCode?.let {
        Text("Código: $it", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      val quantity = item.quantity.displayText()
      val unit = item.unit?.takeIf(String::isNotBlank)?.let { " $it" }.orEmpty()
      Text(
        "Quantidade: $quantity$unit",
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text("Unitário: ${item.unitPrice.displayText().asCurrency()}", fontSize = 12.sp)
        Text(
          "Total: ${item.lineTotal.displayText().asCurrency()}",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

private fun JsonElement?.displayText(): String = when (this) {
  is JsonPrimitive -> content
  null -> "—"
  else -> toString()
}

private fun String.asCurrency(): String =
  if (this == "—" || startsWith("R$")) this else "R$ $this"
