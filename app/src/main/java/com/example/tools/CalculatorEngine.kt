package com.example.tools

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Safe recursive-descent arithmetic expression parser for the built-in keyboard calculator.
 * Supports +, -, *, /, ×, ÷, decimals, parentheses, and unary +/- without eval() or code execution.
 */
object CalculatorEngine {

  private const val MAX_EXPRESSION_LENGTH = 80

  sealed interface EvalResult {
    data class Success(val formatted: String, val value: BigDecimal) : EvalResult

    data class Error(val message: String) : EvalResult
  }

  fun evaluate(rawExpression: String): EvalResult {
    val expr =
      rawExpression
        .trim()
        .replace('×', '*')
        .replace('÷', '/')
        .replace(" ", "")
    if (expr.isEmpty()) return EvalResult.Error("Enter an expression")
    if (expr.length > MAX_EXPRESSION_LENGTH) return EvalResult.Error("Expression too long")

    return try {
      val parser = Parser(expr)
      val value = parser.parseExpression()
      if (!parser.isAtEnd()) {
        return EvalResult.Error("Invalid syntax")
      }
      EvalResult.Success(formatResult(value), value)
    } catch (e: ArithmeticException) {
      EvalResult.Error("Cannot divide by zero")
    } catch (_: IllegalArgumentException) {
      EvalResult.Error("Invalid expression")
    }
  }

  /** Returns a formatted preview string only when [expression] contains an operator and evaluates cleanly. */
  fun evaluatePreview(expression: String): String? {
    val normalized = expression.trim()
    if (normalized.isEmpty()) return null
    val hasOperator = normalized.drop(1).any { it in "+-*/×÷" }
    if (!hasOperator) return null
    return (evaluate(normalized) as? EvalResult.Success)?.formatted
  }

  private fun formatResult(value: BigDecimal): String {
    val stripped = value.setScale(8, RoundingMode.HALF_UP).stripTrailingZeros()
    val plain =
      if (stripped.compareTo(BigDecimal.ZERO) == 0) {
        "0"
      } else if (stripped.precision() > 14 || stripped.scale() < -10) {
        stripped.round(MathContext.DECIMAL64).toString()
      } else {
        stripped.toPlainString()
      }
    return plain
  }

  private class Parser(private val input: String) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= input.length

    fun parseExpression(): BigDecimal {
      var result = parseTerm()
      while (!isAtEnd()) {
        when (input[pos]) {
          '+' -> {
            pos++
            result = result.add(parseTerm(), MathContext.DECIMAL128)
          }
          '-' -> {
            pos++
            result = result.subtract(parseTerm(), MathContext.DECIMAL128)
          }
          else -> break
        }
      }
      return result
    }

    private fun parseTerm(): BigDecimal {
      var result = parseFactor()
      while (!isAtEnd()) {
        when (input[pos]) {
          '*' -> {
            pos++
            result = result.multiply(parseFactor(), MathContext.DECIMAL128)
          }
          '/' -> {
            pos++
            val divisor = parseFactor()
            if (divisor.compareTo(BigDecimal.ZERO) == 0) {
              throw ArithmeticException("Division by zero")
            }
            result = result.divide(divisor, MathContext.DECIMAL128)
          }
          else -> break
        }
      }
      return result
    }

    private fun parseFactor(): BigDecimal {
      if (isAtEnd()) throw IllegalArgumentException("Unexpected end")
      return when (input[pos]) {
        '+' -> {
          pos++
          parseFactor()
        }
        '-' -> {
          pos++
          parseFactor().negate()
        }
        '(' -> {
          pos++
          val inner = parseExpression()
          if (isAtEnd() || input[pos] != ')') {
            throw IllegalArgumentException("Unclosed parenthesis")
          }
          pos++
          inner
        }
        else -> parseNumber()
      }
    }

    private fun parseNumber(): BigDecimal {
      val start = pos
      var hasDot = false
      while (!isAtEnd()) {
        val ch = input[pos]
        if (ch in '0'..'9') {
          pos++
        } else if (ch == '.' && !hasDot) {
          hasDot = true
          pos++
        } else {
          break
        }
      }
      if (start == pos) throw IllegalArgumentException("Expected number")
      val token = input.substring(start, pos)
      if (token == ".") throw IllegalArgumentException("Invalid number")
      return BigDecimal(token)
    }
  }
}
