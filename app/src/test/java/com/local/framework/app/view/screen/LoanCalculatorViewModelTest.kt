package com.local.framework.app.view.screen

import com.local.framework.app.services.TablePriceService
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class LoanCalculatorViewModelTest {
  @Test
  fun interpretsPrincipalDigitsAsCents() {
    val viewModel = LoanCalculatorViewModel(TablePriceService())

    viewModel.updatePrincipal("1000000")
    viewModel.updateMonthlyRate("0")
    viewModel.updateInstallmentCount("1")
    viewModel.calculate()

    assertEquals(
      BigDecimal("10000.00"),
      viewModel.uiState.value.result?.principal
    )
  }
}
