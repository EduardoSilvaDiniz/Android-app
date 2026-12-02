package com.local.framework.app.services

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class TablePriceServiceTest {
  private val service = TablePriceService()

  @Test
  fun zeroInterestDividesPrincipalAcrossInstallments() {
    val result = service.calculate(
      principal = BigDecimal("1000.00"),
      monthlyRatePercent = BigDecimal.ZERO,
      numberOfInstallments = 10
    )

    assertEquals("100.00", result.installments.first().payment.toPlainString())
    assertEquals("0.00", result.totalInterest.toPlainString())
    assertEquals("1000.00", result.totalPaid.toPlainString())
    assertEquals("0.00", result.installments.last().balance.toPlainString())
  }

  @Test
  fun calculatesFixedPriceInstallmentsAndAdjustsFinalPaymentForRounding() {
    val result = service.calculate(
      principal = BigDecimal("1200.00"),
      monthlyRatePercent = BigDecimal("1"),
      numberOfInstallments = 12
    )

    assertEquals("106.62", result.installments.first().payment.toPlainString())
    assertEquals("106.62", result.installments[10].payment.toPlainString())
    assertEquals("106.60", result.installments.last().payment.toPlainString())
    assertEquals("1279.42", result.totalPaid.toPlainString())
    assertEquals("79.42", result.totalInterest.toPlainString())
    assertEquals("0.00", result.installments.last().balance.toPlainString())
  }
}
