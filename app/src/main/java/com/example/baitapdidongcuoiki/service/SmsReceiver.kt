package com.example.baitapdidongcuoiki.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.example.baitapdidongcuoiki.domain.model.Transaction

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {

            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)

            for (sms in messages) {

                val sender = sms.originatingAddress ?: "Unknown"
                val body = sms.messageBody ?: ""

                Log.d("SMS_RAW", body)

                val parsed = parseBankSms(sender, body)

                if (parsed != null) {
                    Log.d("SMS_PARSED", parsed.toString())

                    // 👉 TODO: lưu DB (bước 2)
                    SmsRepository.insert(context, parsed)
                }
            }
        }
    }

    // ===== PARSE PRO =====
    private fun parseBankSms(sender: String, body: String): Transaction? {

        val amount = Regex("""\d{1,3}(,\d{3})*""")
            .find(body)
            ?.value
            ?.replace(",", "")
            ?.toDoubleOrNull() ?: return null

        val lower = body.lowercase()

        // ===== TYPE =====
        val isIncome =
            lower.contains("nhận") ||
                    lower.contains("credit") ||
                    lower.contains("+") ||
                    lower.contains("hoàn tiền")

        val type = if (isIncome) "income" else "expense"

        // ===== ACCOUNT =====
        val account = Regex("""\d{4,}""")
            .find(body)
            ?.value ?: "Unknown"

        // ===== BALANCE =====
        val balance = Regex("""số dư[:\s]*([\d,]+)""", RegexOption.IGNORE_CASE)
            .find(body)
            ?.groupValues?.getOrNull(1)
            ?.replace(",", "")
            ?.toDoubleOrNull()

        // ===== CATEGORY =====
        val category = detectCategory(body)

        return Transaction(
            title = "$category ($account)",
            amount = amount,
            type = type,
            date = System.currentTimeMillis()
        )
    }

    // ===== AUTO CATEGORY =====
    private fun detectCategory(text: String): String {

        val lower = text.lowercase()

        return when {
            lower.contains("lương") -> "Lương"
            lower.contains("ăn") || lower.contains("food") -> "Ăn uống"
            lower.contains("grab") || lower.contains("taxi") -> "Di chuyển"
            lower.contains("shopee") || lower.contains("lazada") -> "Mua sắm"
            lower.contains("điện") || lower.contains("nước") -> "Hóa đơn"
            lower.contains("chuyển khoản") -> "Chuyển khoản"
            else -> "Khác"
        }
    }
}