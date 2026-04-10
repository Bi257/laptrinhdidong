package com.example.baitapdidongcuoiki.ui.screen.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.util.*
import com.example.baitapdidongcuoiki.ui.components.*

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    navController: NavController
) {
    // Sử dụng collectAsStateWithLifecycle để quản lý vòng đời tốt hơn
    val state by viewModel.state.collectAsStateWithLifecycle()

    val formatter = remember {
        NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6FA)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // 🔹 HEADER
        item {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Trợ lý tài chính",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Xin chào 👋",
                    color = Color.Gray
                )
            }
        }

        // 🔹 SUMMARY CARD (FULL WIDTH)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF5B5FEF)
                ),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        "Ví của tôi",
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(Modifier.height(6.dp))

                    // Sử dụng ignoreCase = true để tránh lỗi không khớp chuỗi "income"
                    val total = state.transactions.sumOf {
                        if (it.type.equals("income", ignoreCase = true)) it.amount else -it.amount
                    }

                    Text(
                        formatter.format(total),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val income = state.transactions
                            .filter { it.type.equals("income", ignoreCase = true) }
                            .sumOf { it.amount }

                        val expense = state.transactions
                            .filter { it.type.equals("expense", ignoreCase = true) }
                            .sumOf { it.amount }

                        Column {
                            Text("Thu", color = Color.White.copy(0.7f))
                            Text(
                                "+ ${formatter.format(income)}",
                                color = Color(0xFF4CAF50), // Màu xanh lá rõ hơn
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column {
                            Text("Chi", color = Color.White.copy(0.7f))
                            Text(
                                "- ${formatter.format(expense)}",
                                color = Color(0xFFFF5252), // Màu đỏ rõ hơn
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 🔹 BIỂU ĐỒ
        item {
            val data = state.transactions.takeLast(7).map {
                if (it.type.equals("income", ignoreCase = true)) it.amount.toFloat()
                else -it.amount.toFloat()
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Biểu đồ thu chi (7 GD gần nhất)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(Modifier.height(12.dp))

                    if (data.size > 1) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        ) {
                            val max = data.maxOrNull() ?: 1f
                            val min = data.minOrNull() ?: 0f
                            val range = (max - min).takeIf { it != 0f } ?: 1f

                            val stepX = size.width / (data.size - 1)
                            val path = Path()

                            data.forEachIndexed { i, value ->
                                val x = i * stepX
                                val y = size.height - ((value - min) / range * size.height)

                                if (i == 0) path.moveTo(x, y)
                                else path.lineTo(x, y)
                            }

                            drawPath(
                                path = path,
                                color = Color(0xFF5B5FEF),
                                style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Cần ít nhất 2 giao dịch để vẽ biểu đồ", color = Color.Gray)
                        }
                    }
                }
            }
        }

        // 🔹 TITLE LIST
        item {
            Text(
                "Giao dịch gần đây",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        // 🔹 LIST TRANSACTION
        if (state.transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Chưa có dữ liệu giao dịch", color = Color.Gray)
                        Text("Hãy thêm giao dịch mới bên dưới", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
                    }
                }
            }
        } else {
            // Hiển thị danh sách giao dịch thực tế từ state
            items(state.transactions) { transaction ->
                TransactionItem(transaction, formatter)
            }
        }

        // Khoảng trống dưới cùng để không bị che bởi FloatingActionButton
        item { Spacer(Modifier.height(100.dp)) }
    }
}