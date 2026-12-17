package com.example.pz9filatovpr_24_103

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pz9filatovpr_24_103.ui.theme.CalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorApp()
        }
    }
}

@Composable
fun CalculatorApp() {
    // Вызываем isSystemInDarkTheme() напрямую в Composable-контексте, без remember
    val systemDark = isSystemInDarkTheme()
    var darkTheme by remember { mutableStateOf(systemDark) }

    CalculatorTheme(darkTheme = darkTheme) {
        CalculatorScreen(
            isDark = darkTheme,
            onToggleTheme = { darkTheme = !darkTheme }
        )
    }
}

@Composable
fun CalculatorScreen(
    isDark: Boolean,
    onToggleTheme: () -> Unit
) {
    var display by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableStateOf(0.0) }
    var operation by remember { mutableStateOf("") }
    var isNewNumber by remember { mutableStateOf(true) }

    val backgroundColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
    val textColor = if (isDark) Color.White else Color.Black
    val operatorColor = Color(0xFFFF9500)
    val clearButtonColor = if (isDark) Color(0xFFA5A5A5) else Color(0xFFB0B0B5)
    val clearTextColor = Color.Black

    fun inputNumber(number: String) {
        if (isNewNumber) {
            display = if (number == ".") "0." else number
            isNewNumber = false
        } else {
            if (number == "." && display.contains(".")) return
            display += number
        }
    }

    fun selectOperation(op: String) {
        firstNumber = display.toDoubleOrNull() ?: 0.0
        operation = op
        isNewNumber = true
    }

    fun calculate() {
        val secondNumber = display.toDoubleOrNull() ?: 0.0
        val result = when (operation) {
            "+" -> firstNumber + secondNumber
            "-" -> firstNumber - secondNumber
            "*" -> firstNumber * secondNumber
            "/" -> {
                if (secondNumber == 0.0) {
                    display = "Ошибка"
                    operation = ""
                    isNewNumber = true
                    return
                }
                firstNumber / secondNumber
            }
            else -> secondNumber
        }
        display = if (result % 1.0 == 0.0) {
            result.toLong().toString()
        } else {
            result.toString()
        }
        operation = ""
        isNewNumber = true
    }

    fun percent() {
        val current = display.toDoubleOrNull() ?: 0.0
        val result = if (operation.isNotEmpty()) {
            firstNumber * current / 100.0
        } else {
            current / 100.0
        }
        display = if (result % 1.0 == 0.0) {
            result.toLong().toString()
        } else {
            result.toString()
        }
        isNewNumber = true
    }

    fun clear() {
        display = "0"
        firstNumber = 0.0
        operation = ""
        isNewNumber = true
    }

    val rows = listOf(
        listOf("7", "8", "9", "/"),
        listOf("4", "5", "6", "*"),
        listOf("1", "2", "3", "-"),
        listOf("0", ".", "=", "+")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Калькулятор",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Button(
                onClick = onToggleTheme,
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF444444) else Color(0xFFE0E0E5),
                    contentColor = textColor
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (isDark) "☀ Светлая" else "🌙 Тёмная",
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = display,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            fontSize = 44.sp,
            textAlign = TextAlign.End,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            color = textColor
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { clear() },
                modifier = Modifier
                    .weight(1f)
                    .height(65.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = clearButtonColor,
                    contentColor = clearTextColor
                )
            ) {
                Text("C", fontSize = 24.sp, fontWeight = FontWeight.Medium)
            }
            Button(
                onClick = { percent() },
                modifier = Modifier
                    .weight(1f)
                    .height(65.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = operatorColor,
                    contentColor = Color.White
                )
            ) {
                Text("%", fontSize = 24.sp, fontWeight = FontWeight.Medium)
            }
        }

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { symbol ->
                    CalculatorButton(
                        text = symbol,
                        modifier = Modifier.weight(1f),
                        isOperator = symbol in listOf("+", "-", "*", "/", "="),
                        isDark = isDark,
                        onClick = {
                            when (symbol) {
                                "+", "-", "*", "/" -> selectOperation(symbol)
                                "=" -> calculate()
                                "." -> inputNumber(".")
                                else -> inputNumber(symbol)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    modifier: Modifier = Modifier,
    isOperator: Boolean = false,
    isDark: Boolean = true,
    onClick: () -> Unit
) {
    val numberButtonColor = if (isDark) Color(0xFF333333) else Color(0xFFD1D1D6)
    val numberTextColor = if (isDark) Color.White else Color.Black

    Button(
        onClick = onClick,
        modifier = modifier.height(65.dp),
        shape = RoundedCornerShape(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isOperator) Color(0xFFFF9500) else numberButtonColor,
            contentColor = if (isOperator) Color.White else numberTextColor
        )
    ) {
        Text(
            text = text,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium
        )
    }
}