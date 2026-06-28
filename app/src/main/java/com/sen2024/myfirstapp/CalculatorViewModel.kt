package com.sen2024.myfirstapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlin.math.*

class CalculatorViewModel : ViewModel() {
    var display by mutableStateOf("0")
    var isMatrixMode by mutableStateOf(false)
    
    // Standard Calculator State
    private var firstOperand: Double? = null
    private var pendingOperation: String? = null
    private var shouldResetDisplay = false

    // Matrix State (2x2 for simplicity in this demo)
    var matrixA = mutableStateOf(Array(2) { DoubleArray(2) { 0.0 } })
    var matrixB = mutableStateOf(Array(2) { DoubleArray(2) { 0.0 } })
    var matrixResult by mutableStateOf<Array<DoubleArray>?>(null)

    fun onDigitClick(digit: String) {
        if (display == "0" || shouldResetDisplay) {
            display = digit
            shouldResetDisplay = false
        } else {
            display += digit
        }
    }

    fun onOperationClick(op: String) {
        firstOperand = display.toDoubleOrNull()
        pendingOperation = op
        shouldResetDisplay = true
    }

    fun onEqualClick() {
        val secondOperand = display.toDoubleOrNull()
        if (firstOperand != null && secondOperand != null && pendingOperation != null) {
            val result = when (pendingOperation) {
                "+" -> firstOperand!! + secondOperand
                "-" -> firstOperand!! - secondOperand
                "*" -> firstOperand!! * secondOperand
                "/" -> if (secondOperand != 0.0) firstOperand!! / secondOperand else Double.NaN
                "^" -> firstOperand!!.pow(secondOperand)
                "nCr" -> nCr(firstOperand!!.toInt(), secondOperand.toInt()).toDouble()
                "nPr" -> nPr(firstOperand!!.toInt(), secondOperand.toInt()).toDouble()
                else -> secondOperand
            }
            display = formatResult(result)
            firstOperand = null
            pendingOperation = null
            shouldResetDisplay = true
        }
    }

    fun onClearClick() {
        display = "0"
        firstOperand = null
        pendingOperation = null
        shouldResetDisplay = false
        matrixResult = null
    }

    fun onScientificOperation(op: String) {
        val value = display.toDoubleOrNull() ?: return
        val result = when (op) {
            "sin" -> sin(Math.toRadians(value))
            "cos" -> cos(Math.toRadians(value))
            "tan" -> tan(Math.toRadians(value))
            "sinh" -> sinh(value)
            "cosh" -> cosh(value)
            "tanh" -> tanh(value)
            "log" -> log10(value)
            "ln" -> ln(value)
            "sqrt" -> sqrt(value)
            "!" -> factorial(value.toInt()).toDouble()
            else -> value
        }
        display = formatResult(result)
        shouldResetDisplay = true
    }

    fun toggleMatrixMode() {
        isMatrixMode = !isMatrixMode
    }

    fun calculateMatrixAdd() {
        val res = Array(2) { i ->
            DoubleArray(2) { j ->
                matrixA.value[i][j] + matrixB.value[i][j]
            }
        }
        matrixResult = res
    }

    fun calculateMatrixMult() {
        val res = Array(2) { DoubleArray(2) { 0.0 } }
        for (i in 0..1) {
            for (j in 0..1) {
                for (k in 0..1) {
                    res[i][j] += matrixA.value[i][k] * matrixB.value[k][j]
                }
            }
        }
        matrixResult = res
    }

    private fun formatResult(result: Double): String {
        return if (result.isNaN()) "Error"
        else if (result % 1.0 == 0.0) result.toLong().toString()
        else result.toString()
    }

    private fun factorial(n: Int): Long {
        if (n < 0) return 0
        if (n == 0) return 1
        var res = 1L
        for (i in 1..n) res *= i
        return res
    }

    private fun nCr(n: Int, r: Int): Long {
        if (r < 0 || r > n) return 0
        return factorial(n) / (factorial(r) * factorial(n - r))
    }

    private fun nPr(n: Int, r: Int): Long {
        if (r < 0 || r > n) return 0
        return factorial(n) / factorial(n - r)
    }
}
