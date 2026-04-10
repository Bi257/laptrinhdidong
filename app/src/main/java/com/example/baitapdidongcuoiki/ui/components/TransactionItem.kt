package com.example.baitapdidongcuoiki.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import java.text.NumberFormat
import java.util.*
import com.example.baitapdidongcuoiki.domain.model.Transaction

@Composable
fun TransactionItem(
    transaction: Transaction,
    formatter: NumberFormat = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
) {

    val isIncome = transaction.type.equals("income", ignoreCase = true)

    val amountText = if (isIncome)
        "+${formatter.format(transaction.amount)}"
    else
        "-${formatter.format(transaction.amount)}"

    val amountColor = if (isIncome)
        Color(0xFF4CAF50)
    else
        Color(0xFFF44336)

    val icon = if (isIncome)
        Icons.Default.ArrowDownward
    else
        Icons.Default.ArrowUpward

    val iconBg = if (isIncome)
        Color(0xFF4CAF50).copy(alpha = 0.15f)
    else
        Color(0xFFF44336).copy(alpha = 0.15f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // 🔹 ICON
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = amountColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 🔹 TITLE + DATE (future expand)
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    transaction.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    if (isIncome) "Thu nhập" else "Chi tiêu",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }

            // 🔹 AMOUNT
            Text(
                text = amountText,
                color = amountColor,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}