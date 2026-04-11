package com.example.baitapdidongcuoiki.ui.screen.tax

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TaxScreen(
    viewModel: TaxViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))

    val animatedTax by animateFloatAsState(
        targetValue = state.tax.toFloat(),
        label = "tax_animation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Thuế TNCN (lũy tiến)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Nhập thu nhập theo nguồn (lương, cho thuê nhà, khác). " +
                "Áp dụng giảm trừ 11 triệu/tháng + 4,4 triệu/người phụ thuộc.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = state.salaryInput,
            onValueChange = viewModel::onSalaryChange,
            label = { Text("Thu nhập từ lương / tiền công (VNĐ)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.rentalInput,
            onValueChange = viewModel::onRentalChange,
            label = { Text("Thu nhập cho thuê tài sản (VD: nhà) (VNĐ)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.otherIncomeInput,
            onValueChange = viewModel::onOtherIncomeChange,
            label = { Text("Thu nhập khác (VNĐ)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Người phụ thuộc: ${state.dependents}",
                style = MaterialTheme.typography.bodyLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = viewModel::decrementDependents) {
                    Icon(Icons.Default.Remove, contentDescription = "Giảm")
                }
                IconButton(onClick = viewModel::incrementDependents) {
                    Icon(Icons.Default.Add, contentDescription = "Tăng")
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Tổng thu nhập tính thuế", fontWeight = FontWeight.Medium)
                Text(formatter.format(state.grossIncome))

                Spacer(modifier = Modifier.height(8.dp))
                Text("Giảm trừ bản thân", fontWeight = FontWeight.Medium)
                Text(formatter.format(state.personalDeduction))

                Spacer(modifier = Modifier.height(8.dp))
                Text("Giảm trừ người phụ thuộc", fontWeight = FontWeight.Medium)
                Text(formatter.format(state.dependantDeduction))

                Spacer(modifier = Modifier.height(8.dp))
                Text("Thu nhập chịu thuế", fontWeight = FontWeight.Medium)
                Text(formatter.format(state.taxableIncome))

                Spacer(modifier = Modifier.height(8.dp))
                Text("Thuế phải nộp (biểu lũy tiến từng phần)", fontWeight = FontWeight.Bold)
                Text(
                    formatter.format(animatedTax.toDouble()),
                    color = Color(0xFFC62828),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Button(
            onClick = {
                Toast.makeText(
                    context,
                    viewModel.settlementSummaryText(),
                    Toast.LENGTH_LONG
                ).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Quyết toán thuế (xem tóm tắt)")
        }
    }
}
