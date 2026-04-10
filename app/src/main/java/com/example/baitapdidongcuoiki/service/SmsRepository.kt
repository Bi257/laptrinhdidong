package com.example.baitapdidongcuoiki.service

import android.content.Context
import android.util.Log
import com.example.baitapdidongcuoiki.domain.model.Notification
import com.example.baitapdidongcuoiki.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object SmsRepository {

    // ==================== IN-MEMORY CHO THÔNG BÁO (tạm thời) ====================
    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notificationsFlow: Flow<List<Notification>> = _notifications.asStateFlow()

    // Thêm thông báo mới (gọi từ SmsReceiver / NotificationListener)
    fun insertNotification(notification: Notification) {
        _notifications.value = _notifications.value + notification
        Log.d("SmsRepository", "📩 Thêm thông báo: ${notification.title}")
    }

    // Method mà NotificationViewModel cần
    fun getAllNotifications(): Flow<List<Notification>> = notificationsFlow

    // ==================== INSERT TRANSACTION (giữ nguyên code cũ) ====================
    fun insert(context: Context, transaction: Transaction) {
        Log.d("DB", "Insert Transaction: $transaction")

        // TODO: Sau này thay bằng Room thật
        // AppDatabase.getInstance(context)
        //     .transactionDao()
        //     .insert(transaction)
    }
}