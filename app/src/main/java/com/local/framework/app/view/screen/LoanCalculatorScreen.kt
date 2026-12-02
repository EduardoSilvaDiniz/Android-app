package com.local.framework.app.view.screen

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.framework.app.formatter.BrazilianMoneyVisualTransformation
import com.local.framework.app.services.TablePriceInstallment
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanCalculatorScreen(
  onBack: () -> Unit,
  viewModel: LoanCalculatorViewModel = hiltViewModel()
) {
  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
  val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
  val context = LocalContext.current
  var showDatePicker by remember { mutableStateOf(false) }
  val dateFormatter = remember {
    SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply {
      timeZone = TimeZone.getTimeZone("UTC")
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text("TABELA PRICE", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background
        )
      )
    }
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item {
        Text(
          "Informe os dados do empréstimo para calcular parcelas fixas pelo sistema Price.",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          style = MaterialTheme.typography.bodyMedium
        )
      }
      item {
        OutlinedTextField(
          value = uiState.principal,
          onValueChange = viewModel::updatePrincipal,
          label = { Text("Valor do empréstimo") },
          placeholder = { Text("Ex.: 10.000,00") },
          prefix = { Text("R$ ") },
          visualTransformation = BrazilianMoneyVisualTransformation(),
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
          ),
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      }
      item {
        OutlinedTextField(
          value = uiState.monthlyRate,
          onValueChange = viewModel::updateMonthlyRate,
          label = { Text("Taxa de juros mensal") },
          placeholder = { Text("Ex.: 2,5") },
          suffix = { Text("%") },
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
          ),
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      }
      item {
        OutlinedTextField(
          value = uiState.installmentCount,
          onValueChange = viewModel::updateInstallmentCount,
          label = { Text("Número de parcelas") },
          placeholder = { Text("Ex.: 12") },
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
          ),
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      }
      item {
        OutlinedTextField(
          value = dateFormatter.format(uiState.firstDueDateMillis),
          onValueChange = {},
          readOnly = true,
          label = { Text("Data do primeiro vencimento") },
          trailingIcon = {
            IconButton(onClick = { showDatePicker = true }) {
              Icon(Icons.Default.CalendarMonth, contentDescription = "Escolher data")
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .clickable { showDatePicker = true }
        )
      }
      item {
        Button(
          onClick = viewModel::calculate,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("Calcular")
        }
      }
      uiState.error?.let { error ->
        item {
          Text(error, color = MaterialTheme.colorScheme.error)
        }
      }
      uiState.result?.let { result ->
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer
            )
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(
                "RESUMO DO FINANCIAMENTO",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
              )
              SummaryRow(
                "Valor da parcela",
                currencyFormatter.format(result.installments.first().payment)
              )
              SummaryRow("Total pago", currencyFormatter.format(result.totalPaid))
              SummaryRow("Total de juros", currencyFormatter.format(result.totalInterest))
            }
          }
        }
        item {
          Text(
            "CRONOGRAMA DE PARCELAS",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
          )
        }
        items(result.installments, key = TablePriceInstallment::number) { installment ->
          InstallmentCard(
            installment = installment,
            dueDate = dueDateForInstallment(
              firstDueDateMillis = uiState.firstDueDateMillis,
              installmentNumber = installment.number,
              dateFormatter = dateFormatter
            ),
            currencyFormatter = currencyFormatter
          )
        }
        item {
          Button(
            onClick = {
              val message = buildShareMessage(
                principal = currencyFormatter.format(result.principal),
                installmentCount = result.installments.size,
                monthlyPayment = currencyFormatter.format(result.installments.first().payment),
                firstDueDate = dateFormatter.format(uiState.firstDueDateMillis),
                installments = result.installments,
                firstDueDateMillis = uiState.firstDueDateMillis,
                dateFormatter = dateFormatter,
                currencyFormatter = currencyFormatter
              )
              val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
              }
              context.startActivity(Intent.createChooser(shareIntent, "Compartilhar empréstimo"))
            },
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Text(" Compartilhar")
          }
        }
      }
    }
  }
  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(
      initialSelectedDateMillis = uiState.firstDueDateMillis
    )
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let(viewModel::updateFirstDueDate)
            showDatePicker = false
          }
        ) {
          Text("Confirmar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text("Cancelar")
        }
      }
    ) {
      DatePicker(state = datePickerState)
    }
  }
}

@Composable
private fun SummaryRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(label)
    Text(value, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
private fun InstallmentCard(
  installment: TablePriceInstallment,
  dueDate: String,
  currencyFormatter: NumberFormat
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Parcela ${installment.number}", fontWeight = FontWeight.Bold)
        Text(currencyFormatter.format(installment.payment), fontWeight = FontWeight.Bold)
      }
      SummaryRow("Vencimento", dueDate)
      SummaryRow("Juros", currencyFormatter.format(installment.interest))
      SummaryRow("Amortização", currencyFormatter.format(installment.amortization))
      SummaryRow("Saldo devedor", currencyFormatter.format(installment.balance))
    }
  }
}

private fun dueDateForInstallment(
  firstDueDateMillis: Long,
  installmentNumber: Int,
  dateFormatter: SimpleDateFormat
): String {
  val firstDueDate = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
    timeInMillis = firstDueDateMillis
  }
  val dueDate = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
    timeInMillis = firstDueDateMillis
    set(Calendar.DAY_OF_MONTH, 1)
    add(Calendar.MONTH, installmentNumber - 1)
    set(
      Calendar.DAY_OF_MONTH,
      minOf(firstDueDate.get(Calendar.DAY_OF_MONTH), getActualMaximum(Calendar.DAY_OF_MONTH))
    )
  }
  return dateFormatter.format(dueDate.time)
}

private fun buildShareMessage(
  principal: String,
  installmentCount: Int,
  monthlyPayment: String,
  firstDueDate: String,
  installments: List<TablePriceInstallment>,
  firstDueDateMillis: Long,
  dateFormatter: SimpleDateFormat,
  currencyFormatter: NumberFormat
): String = buildString {
  appendLine("Emprestimo:")
  appendLine("Parcelado em: ${installmentCount}x")
  appendLine("Valor: $principal")
  appendLine("Valor mensal: $monthlyPayment")
  appendLine("Primeiro vencimento: $firstDueDate")
  appendLine()
  appendLine("Vencimentos:")
  installments.forEach { installment ->
    appendLine(
      "${installment.number}ª parcela: ${
        dueDateForInstallment(firstDueDateMillis, installment.number, dateFormatter)
      } — ${currencyFormatter.format(installment.payment)}"
    )
  }
}
