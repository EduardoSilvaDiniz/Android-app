package com.hardware.scanner.app.view.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hardware.scanner.app.model.entity.NfceReceipt

@Composable
fun MenuScreen(
  onNavigateToPreview: () -> Unit,
  onNavigateToReceipt: (String) -> Unit,
  viewModel: MenuViewModel = hiltViewModel()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = androidx.compose.foundation.layout.PaddingValues(
        start = 18.dp,
        top = 20.dp,
        end = 18.dp,
        bottom = 28.dp
      ),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth()
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(26.dp)
            )
          }
          Spacer(Modifier.width(12.dp))
          Column {
            Text(
              text = "Automação local",
              fontSize = 23.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground
            )
            Text(
              text = "Notas fiscais e consultas em um só lugar",
              fontSize = 13.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      item {
        Card(
          onClick = onNavigateToPreview,
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                "LEITOR DE NOTA FISCAL",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
              )
              Spacer(Modifier.height(5.dp))
              Text(
                "Escanear QR Code",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
              )
              Spacer(Modifier.height(4.dp))
              Text(
                "Enviar o link da NFC-e para sua automação no n8n",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onPrimary
              )
            }
            Spacer(Modifier.width(12.dp))
            Box(
              modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "Abrir leitor de QR Code",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(26.dp)
              )
            }
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "PESQUISA MANUAL",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          OutlinedTextField(
            value = "",
            onValueChange = {},
            enabled = false,
            readOnly = true,
            placeholder = { Text("Pesquisa manual de notas fiscais") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
          )
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.tertiaryContainer
            )
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer
              )
              Text(
                text = "Lembrete: a pesquisa manual ainda precisa de implementação para notas fiscais.",
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                fontSize = 12.sp
              )
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column {
            Text(
              "NOTAS FISCAIS",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              "${uiState.receipts.size} notas carregadas",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          IconButton(
            onClick = viewModel::refreshReceipts,
            enabled = !uiState.isLoading
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Atualizar notas fiscais",
              tint = MaterialTheme.colorScheme.primary
            )
          }
        }
      }

      if (uiState.isLoading) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Text(
              "Buscando notas no n8n...",
              modifier = Modifier.padding(top = 8.dp),
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      uiState.error?.let { error ->
        item {
          Card(
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.errorContainer
            )
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(error, color = MaterialTheme.colorScheme.onErrorContainer)
              Text(
                "Confira se o webhook GET /webhook-test/receipts está configurado no n8n.",
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodySmall
              )
              Text(
                "Tentar novamente",
                modifier = Modifier.clickable(onClick = viewModel::refreshReceipts),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }

      if (!uiState.isLoading && uiState.error == null && uiState.receipts.isEmpty()) {
        item {
          Text(
            "Nenhuma nota fiscal recebida ainda.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 8.dp)
          )
        }
      }

      itemsIndexed(
        items = uiState.receipts,
        key = { index, receipt ->
          when {
            receipt.id > 0L -> "id:${receipt.id}"
            receipt.accessKey.isNotBlank() -> "key:${receipt.accessKey}"
            else -> "row:$index"
          }
        }
      ) { _, receipt ->
        ReceiptCard(
          receipt = receipt,
          onClick = { onNavigateToReceipt(receipt.accessKey) }
        )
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
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(15.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          Icons.AutoMirrored.Filled.ReceiptLong,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary
        )
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          receipt.issuerName?.takeIf(String::isNotBlank) ?: "Emitente não informado",
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          "NFC-e ${receipt.invoiceNumber ?: receipt.accessKey.takeLast(8).ifBlank { "sem chave" }}",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 13.sp
        )
        Text(
          listOfNotNull(receipt.issuedAt, "${receipt.totalItems} itens").joinToString(" • "),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 12.sp
        )
      }
      Icon(
        Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = if (receipt.accessKey.isNotBlank()) {
          "Ver compras da nota"
        } else {
          "Nota sem chave de acesso"
        },
        tint = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}
