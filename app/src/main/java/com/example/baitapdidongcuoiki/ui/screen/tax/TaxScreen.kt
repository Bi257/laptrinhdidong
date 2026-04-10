package com.example.baitapdidongcuoiki.ui.screen.tax

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import java.text.NumberFormat
import java.util.*

@Composable
fun TaxScreen() {

    var income by remember { mutableStateOf("") }
    var dependents by remember { mutableStateOf(0) }

    val formatter = remember {
        NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    }

    val incomeValue = income.toDoubleOrNull() ?: 0.0

    // ===== LOGIC THUẾ =====
    val deduction = 11_000_000 + dependents * 4_400_000
    val taxable = (incomeValue - deduction).coerceAtLeast(0.0)

    val taxRate = when {
        taxable <= 5_000_000 -> 0.05
        taxable <= 10_000_000 -> 0.1
        else -> 0.15
    }

    val tax = taxable * taxRate

    // ===== ANIMATION =====
    val animatedTax by animateFloatAsState(
        targetValue = tax.toFloat(),
        label = "tax_animation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text(
            "Tính thuế TNCN",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // ===== INPUT =====
        OutlinedTextField(
            value = income,
            onValueChange = { income = it.filter { c -> c.isDigit() } }, // tránh crash
            label = { Text("Tổng thu nhập (VNĐ)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        // ===== NGƯỜI PHỤ THUỘC =====
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                "Người phụ thuộc: $dependents",
                style = MaterialTheme.typography.bodyLarge
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                IconButton(
                    onClick = { if (dependents > 0) dependents-- }
                ) {
                    Icon(Icons.Default.Remove, contentDescription = null)
                }

                IconButton(
                    onClick = { dependents++ }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }
        }

        // ===== CARD RESULT =====
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE3F2FD)
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                Text("Thu nhập chịu thuế", fontWeight = FontWeight.Medium)
                Text(formatter.format(taxable))

                Spacer(modifier = Modifier.height(8.dp))

                Text("Mức thuế áp dụng", fontWeight = FontWeight.Medium)
                Text("${(taxRate * 100).toInt()}%")

                Spacer(modifier = Modifier.height(8.dp))

                Text("Thuế phải nộp", fontWeight = FontWeight.Bold)

                Text(
                    formatter.format(animatedTax),
                    color = Color.Red,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        // ===== BUTTON =====
        Button(
            onClick = {
                // TODO: API hoặc lưu DB
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Quyết toán thuế")
        }
    }
}