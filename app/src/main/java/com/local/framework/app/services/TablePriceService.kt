package com.local.framework.app.services

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import javax.inject.Inject
import javax.inject.Singleton

data class TablePriceInstallment(
  val number: Int,
  val payment: BigDecimal,
  val interest: BigDecimal,
  val amortization: BigDecimal,
  val balance: BigDecimal
)

data class TablePriceResult(
  val principal: BigDecimal,
  val installments: List<TablePriceInstallment>,
  val totalPaid: BigDecimal,
  val totalInterest: BigDecimal
)

@Singleton
class TablePriceService {
  @Inject
  constructor()

  fun calculate(
    principal: BigDecimal,
    monthlyRatePercent: BigDecimal,
    numberOfInstallments: Int
  ): TablePriceResult {
    require(principal > BigDecimal.ZERO) { "O valor do empréstimo deve ser maior que zero." }
    require(monthlyRatePercent >= BigDecimal.ZERO) { "A taxa de juros não pode ser negativa." }
    require(numberOfInstallments > 0) { "Informe um número de parcelas maior que zero." }

    val principalAmount = principal.setScale(CURRENCY_SCALE, ROUNDING_MODE)
    val monthlyRate = monthlyRatePercent.divide(ONE_HUNDRED, CALCULATION_CONTEXT)
    val payment = calculatePayment(principalAmount, monthlyRate, numberOfInstallments)
    var balance = principalAmount
    var totalPaid = BigDecimal.ZERO.setScale(CURRENCY_SCALE)
    var totalInterest = BigDecimal.ZERO.setScale(CURRENCY_SCALE)

    val installments = (1..numberOfInstallments).map { number ->
      val interest = balance.multiply(monthlyRate).setScale(CURRENCY_SCALE, ROUNDING_MODE)
      val installmentPayment = if (number == numberOfInstallments) {
        balance.add(interest).setScale(CURRENCY_SCALE, ROUNDING_MODE)
      } else {
        payment
      }
      val amortization = installmentPayment.subtract(interest).setScale(CURRENCY_SCALE, ROUNDING_MODE)
      balance = balance.subtract(amortization).setScale(CURRENCY_SCALE, ROUNDING_MODE)
      if (balance < BigDecimal.ZERO) balance = BigDecimal.ZERO.setScale(CURRENCY_SCALE)
      totalPaid = totalPaid.add(installmentPayment)
      totalInterest = totalInterest.add(interest)

      TablePriceInstallment(
        number = number,
        payment = installmentPayment,
        interest = interest,
        amortization = amortization,
        balance = balance
      )
    }

    return TablePriceResult(
      principal = principalAmount,
      installments = installments,
      totalPaid = totalPaid,
      totalInterest = totalInterest
    )
  }

  private fun calculatePayment(
    principal: BigDecimal,
    monthlyRate: BigDecimal,
    numberOfInstallments: Int
  ): BigDecimal {
    if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
      return principal.divide(
        BigDecimal(numberOfInstallments),
        CURRENCY_SCALE,
        ROUNDING_MODE
      )
    }

    val growthFactor = BigDecimal.ONE.add(monthlyRate).pow(numberOfInstallments, CALCULATION_CONTEXT)
    val discountFactor = BigDecimal.ONE.divide(growthFactor, CALCULATION_CONTEXT)
    val denominator = BigDecimal.ONE.subtract(discountFactor)
    return principal.multiply(monthlyRate)
      .divide(denominator, CALCULATION_CONTEXT)
      .setScale(CURRENCY_SCALE, ROUNDING_MODE)
  }

  private companion object {
    const val CURRENCY_SCALE = 2
    val ROUNDING_MODE = RoundingMode.HALF_UP
    val CALCULATION_CONTEXT = MathContext.DECIMAL128
    val ONE_HUNDRED = BigDecimal("100")
  }
}
