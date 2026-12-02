package com.local.framework.app.view.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.framework.app.model.entity.NfceReceipt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NfceReceiptsScreen(
  onBack: () -> Unit,
  onNavigateToReceipt: (Long) -> Unit,
  viewModel: NfceReceiptsViewModel = hiltViewModel()
) {
  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text("NOTAS FISCAIS", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
          }
        },
        actions = {
          IconButton(onClick = viewModel::refreshReceipts, enabled = !uiState.isLoading) {
            Icon(Icons.Default.Refresh, contentDescription = "Atualizar notas fiscais")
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
          Text("Buscando notas fiscais...", modifier = Modifier.padding(top = 12.dp))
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
            "Confira se o webhook GET /webhook/receipts está configurado no n8n.",
            modifier = Modifier.padding(top = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          IconButton(onClick = viewModel::refreshReceipts) {
            Icon(Icons.Default.Refresh, contentDescription = "Tentar novamente")
          }
        }
      }

      uiState.receipts.isEmpty() -> {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Text(
            "Nenhuma nota fiscal recebida ainda.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      else -> {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(padding),
          contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          item {
            Text(
              "${uiState.receipts.size} notas fiscais",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          items(uiState.receipts) { receipt ->
            ReceiptCard(receipt) {
              onNavigateToReceipt(receipt.id)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ReceiptCard(receipt: NfceReceipt, onClick: () -> Unit) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(enabled = receipt.accessKey.isNotBlank(), onClick = onClick),
    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(15.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          receipt.issuerName?.takeIf(String::isNotBlank) ?: "Emitente não informado",
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          "NFC-e ${receipt.invoiceNumber ?: receipt.accessKey.takeLast(8).ifBlank { "sem chave" }}",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          style = MaterialTheme.typography.bodySmall
        )
        Text(
          listOfNotNull(receipt.issuedAt, "${receipt.totalItems} itens").joinToString(" • "),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          style = MaterialTheme.typography.bodySmall
        )
      }
    }
  }
}
