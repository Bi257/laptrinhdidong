package com.example.baitapdidongcuoiki.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.example.baitapdidongcuoiki.domain.model.Transaction
import com.example.baitapdidongcuoiki.domain.usecase.UseCases
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var useCases: UseCases

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)

        for (sms in messages) {
            val sender = sms.originatingAddress ?: "Unknown"
            val body = sms.messageBody ?: ""

            Log.d("SMS_RAW", "[$sender] $body")

            val parsed = parseBankSms(sender, body)

            if (parsed != null) {
                Log.d("SMS_PARSED", "Giao dịch: ${parsed.title} | ${parsed.amount} VND")

                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        useCases.addTransactionUseCase(parsed)
                        Log.d("SMS_SUCCESS", "Đã lưu vào Room thành công!")
                    } catch (e: Exception) {
                        Log.e("SMS_ERROR", "Lỗi database: ${e.message}")
                    }
                }
            }
        }
    }

    private fun parseBankSms(sender: String, body: String): Transaction? {
        val lower = body.lowercase()

        // 1. Kiểm tra từ khóa ngân hàng
        val bankKeywords = listOf("số dư", "so du", "tk", "tai khoan", "chuyển khoản", "credit", "debit", "vnd", "vcb", "bidv")
        if (bankKeywords.none { lower.contains(it) }) return null

        // 2. Regex bóc tách số tiền
        val amount = Regex("""([+-]?\d{1,3}(?:[.,]\d{3})+)""")
            .find(body)
            ?.value
            ?.replace("+", "")
            ?.replace("-", "")
            ?.replace(",", "")
            ?.replace(".", "")
            ?.toDoubleOrNull() ?: return null

        // 3. Xác định Thu nhập (Income) hay Chi tiêu (Expense)
        val isIncome = lower.contains("+") ||
                lower.contains("nhận") ||
                lower.contains("ghi có") ||
                lower.contains("tiền vào") ||
                lower.contains("hoàn tiền")

        val type = if (isIncome) "income" else "expense"

        // 4. Bóc tách NỘI DUNG (Phần bạn muốn thêm)
        // Tìm sau chữ "ND", "Noi dung", "Nội dung" hoặc lấy phần cuối tin nhắn
        val noteRegex = Regex("""(?:ND|Noi dung|nội dung|Content)[:\s]*(.*)""", RegexOption.IGNORE_CASE)
        val extractedContent = noteRegex.find(body)?.groupValues?.getOrNull(1)?.trim()

        // 5. Xác định Category để làm dự phòng nếu không có ND
        val category = detectCategory(body, type)

        // 6. Lấy thông tin phụ (Số tài khoản, Số dư)
        val account = Regex("""\b\d{3,6}\b""").find(body)?.value ?: "Bank"
        val balance = Regex("""(?:số dư|so du)[:\s]*([\d.,]+)""", RegexOption.IGNORE_CASE)
            .find(body)?.groupValues?.getOrNull(1)

        return Transaction(
            id = 0, // Room auto-generate
            // Ưu tiên hiển thị Nội dung bóc tách được, nếu không có thì hiện Category
            title = if (!extractedContent.isNullOrBlank()) extractedContent else "$category - $sender",
            amount = amount,
            type = type,
            date = System.currentTimeMillis(),
            note = buildString {
                append("Tài khoản: $account")
                balance?.let { append(" | Số dư: $it VND") }
                append(" | Gốc: $body")
            }
        )
    }

    private fun detectCategory(text: String, type: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("lương") || lower.contains("salary") -> "Lương"
            lower.contains("grab") || lower.contains("be") || lower.contains("taxi") -> "Di chuyển"
            lower.contains("shopee") || lower.contains("lazada") || lower.contains("tiki") -> "Mua sắm"
            lower.contains("ăn") || lower.contains("food") || lower.contains("quán") || lower.contains("cafe") -> "Ăn uống"
            lower.contains("điện") || lower.contains("nước") || lower.contains("internet") -> "Hóa đơn"
            lower.contains("hoàn tiền") -> "Hoàn tiền"
            else -> if (type == "income") "Thu nhập khác" else "Chi tiêu khác"
        }
    }
}