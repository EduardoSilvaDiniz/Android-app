package com.local.framework.app.formatter

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class BrazilianMoneyVisualTransformation : VisualTransformation {

  override fun filter(text: AnnotatedString): TransformedText {
    val digits = text.text.filter(Char::isDigit).take(15)
    val integerPart = digits
      .dropLast(2)
      .ifEmpty { "0" }

    val decimalPart = digits
      .takeLast(2)
      .padStart(2, '0')

    val formattedInteger = integerPart
      .reversed()
      .chunked(3)
      .joinToString(".")
      .reversed()

    val formatted = "$formattedInteger,$decimalPart"

    // Guarda a posição de cada dígito no texto formatado.
    val digitPositions = formatted
      .mapIndexedNotNull { index, char ->
        if (char.isDigit()) index + 1 else null
      }.takeLast(digits.length)

    val offsetMapping = object : OffsetMapping {

      override fun originalToTransformed(offset: Int): Int {
        if (digits.isEmpty()) return formatted.length
        val safeOffset = offset.coerceIn(0, digits.length)
        return when {
          safeOffset == 0 -> 0
          safeOffset == digits.length -> formatted.length
          else -> digitPositions[safeOffset - 1]
        }
      }


      override fun transformedToOriginal(offset: Int): Int {
        val safeOffset = offset.coerceIn(0, formatted.length)
        return digitPositions.count { it <= safeOffset }.coerceIn(0, digits.length)
      }
    }

    return TransformedText(
      AnnotatedString(formatted),
      offsetMapping
    )
  }
}