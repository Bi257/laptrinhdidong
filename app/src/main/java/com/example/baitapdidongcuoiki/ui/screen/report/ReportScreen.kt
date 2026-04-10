package com.example.baitapdidongcuoiki.ui.screen.report

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.baitapdidongcuoiki.domain.model.Transaction
import com.example.baitapdidongcuoiki.export.ExcelExporter
import com.example.baitapdidongcuoiki.export.PdfExporter
import com.example.baitapdidongcuoiki.ui.components.TransactionItem
import com.example.baitapdidongcuoiki.ui.screen.home.HomeViewModel
import java.text.NumberFormat
import java.util.*

@Composable
fun ReportScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val transactions = state.transactions

    val formatter = remember { NumberFormat.getCurrencyInstance(Locale("vi", "VN")) }

    val totalIncome = transactions
        .filter { it.type == "income" }
        .sumOf { it.amount }

    val totalExpense = transactions
        .filter { it.type == "expense" }
        .sumOf { it.amount }

    val balance = totalIncome - totalExpense

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6FA)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // HEADER
        item {
            Text(
                "Báo cáo tài chính",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        // SUMMARY CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tổng quan", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text("Tổng thu: ${formatter.format(totalIncome)}", color = Color(0xFF4CAF50))
                    Text("Tổng chi: ${formatter.format(totalExpense)}", color = Color(0xFFF44336))
                    Text(
                        "Số dư: ${formatter.format(balance)}",
                        fontWeight = FontWeight.Bold,
                        color = if (balance >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
                    )
                }
            }
        }

        // EXPORT BUTTONS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // EXCEL
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        ExcelExporter.export(context, transactions)  // đã truyền transactions
                        Toast.makeText(context, "Đã xuất Excel thành công!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Xuất Excel")
                }

                // PDF
                Button(
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350)),
                    onClick = {
                        val file = PdfExporter.export(context, transactions)  // dùng hàm mới nhất quán
                        Toast.makeText(
                            context,
                            "Đã xuất PDF: ${file.absolutePath}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Xuất PDF")
                }
            }
        }

        // LIST TITLE
        item {
            Text(
                "Chi tiết giao dịch",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }

        // LIST
        if (transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Chưa có dữ liệu giao dịch nào", color = Color.Gray)
                }
            }
        } else {
            items(transactions) { transaction ->
                TransactionItem(transaction, formatter)
            }
        }

        item {
            Spacer(Modifier.height(80.dp))
        }
    }
}