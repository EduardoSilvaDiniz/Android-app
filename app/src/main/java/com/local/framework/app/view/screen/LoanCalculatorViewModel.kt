package com.local.framework.app.view.screen

import androidx.lifecycle.ViewModel
import com.local.framework.app.services.TablePriceResult
import com.local.framework.app.services.TablePriceService
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private fun todayUtcMillis(): Long {
  val today = Calendar.getInstance()
  return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
    clear()
    set(today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH))
  }.timeInMillis
}

data class LoanCalculatorUiState(
  val principal: String = "",
  val monthlyRate: String = "",
  val installmentCount: String = "",
  val firstDueDateMillis: Long = todayUtcMillis(),
  val result: TablePriceResult? = null,
  val error: String? = null
)

@HiltViewModel
class LoanCalculatorViewModel @Inject constructor(
  private val tablePriceService: TablePriceService
) : ViewModel() {
  private val _uiState = MutableStateFlow(LoanCalculatorUiState())
  val uiState: StateFlow<LoanCalculatorUiState> = _uiState.asStateFlow()

  fun updatePrincipal(value: String) {
    val digits = value.filter { it in '0'..'9' }.take(15)
    _uiState.value = _uiState.value.copy(principal = digits, result = null, error = null)
  }

  fun updateMonthlyRate(value: String) {
    val filtered = buildString {
      value.forEach { char ->
        when {
          char in '0'..'9' -> append(char)
          char == ',' && !contains(',') -> append(char)
        }
      }
    }
    val numericValue = filtered.replace(',', '.').toBigDecimalOrNull()
    if (numericValue != null && numericValue > HUNDRED) return
    _uiState.update { it.copy(monthlyRate = filtered, result = null, error = null) }
  }

  fun updateInstallmentCount(value: String) {
    val filtered = value.filter { it in '0'..'9' }
    if (
      filtered.length > 2 ||
      filtered.toIntOrNull()?.let { it > MAX_INSTALLMENTS } == true
    ) return
    _uiState.update { it.copy(installmentCount = filtered, result = null, error = null) }
  }

  fun updateFirstDueDate(dateMillis: Long) {
    _uiState.value = _uiState.value.copy(
      firstDueDateMillis = dateMillis,
      result = null,
      error = null
    )
  }

  fun calculate() {
    val state = _uiState.value
    val principal = parseMoney(state.principal)
    if (principal == null) {
      _uiState.value = state.copy(
        result = null,
        error = "Informe um valor de empréstimo válido."
      )
      return
    }

    val monthlyRate = parseDecimal(state.monthlyRate)
    if (monthlyRate == null) {
      _uiState.value = state.copy(
        result = null,
        error = "Informe uma taxa mensal válida."
      )
      return
    }

    val installmentCount = state.installmentCount.toIntOrNull()
    if (installmentCount == null || installmentCount !in 1..MAX_INSTALLMENTS) {
      _uiState.value = state.copy(
        result = null,
        error = "Informe de 1 a $MAX_INSTALLMENTS parcelas."
      )
      return
    }

    try {
      _uiState.value = state.copy(
        result = tablePriceService.calculate(principal, monthlyRate, installmentCount),
        error = null
      )
    } catch (exception: IllegalArgumentException) {
      _uiState.value = state.copy(result = null, error = exception.message)
    }
  }

  private fun parseDecimal(input: String): BigDecimal? {
    val value = input.trim().replace(" ", "")
    if (value.isEmpty()) return null
    val normalized = if (value.contains(',')) {
      value.replace(".", "").replace(',', '.')
    } else {
      value
    }
    if (!normalized.matches(DECIMAL_PATTERN)) return null
    return normalized.toBigDecimalOrNull()
  }

  private fun parseMoney(input: String): BigDecimal? {
    val digits = input.filter { it in '0'..'9' }
    if (digits.isEmpty()) return null
    return digits.toBigDecimalOrNull()?.movePointLeft(2)
  }

  private companion object {
    const val MAX_INSTALLMENTS = 12
    val DECIMAL_PATTERN = Regex("[+-]?\\d+(\\.\\d+)?")
    val HUNDRED = BigDecimal("100")
  }
}
