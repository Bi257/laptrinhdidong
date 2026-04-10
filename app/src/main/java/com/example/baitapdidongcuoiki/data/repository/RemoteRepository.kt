package com.example.baitapdidongcuoiki.data.repository

import com.example.baitapdidongcuoiki.data.local.TransactionDao
import com.example.baitapdidongcuoiki.data.remote.ApiService
import com.example.baitapdidongcuoiki.data.remote.dto.BalanceRequest
import com.example.baitapdidongcuoiki.data.remote.dto.ExchangeRateDto
import javax.inject.Inject

class RemoteRepository @Inject constructor(
    private val api: ApiService,
    private val dao: TransactionDao
) {

    // ===== SYNC LOCAL → SERVER =====
    suspend fun syncTransactions() {
        try {
            val localData = dao.getAllOnce() // 👉 lấy từ Room

            val response = api.syncTransactions(localData)

            if (response.isSuccessful) {
                // 👉 Có thể đánh dấu isSynced ở đây nếu cần
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ===== UPDATE BALANCE =====
    suspend fun updateBalance(balance: Double) {
        try {
            val request = BalanceRequest(balance)

            api.updateWalletBalance(request)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ===== GET EXCHANGE RATE =====
    suspend fun getExchangeRates(): List<ExchangeRateDto> {
        return try {
            val response = api.getExchangeRates()

            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }

        } catch (e: Exception) {
            emptyList()
        }
    }
}