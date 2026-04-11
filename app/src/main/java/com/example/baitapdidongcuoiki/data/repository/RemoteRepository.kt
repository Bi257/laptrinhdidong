package com.example.baitapdidongcuoiki.data.repository

import android.util.Log
import com.example.baitapdidongcuoiki.api.BinanceApi
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Đồng bộ dữ liệu “backend” theo đề: tỷ giá ngoại tệ (USD, VND) + tham chiếu giá vàng (PAXG).
 * Đồng bộ giao dịch Firestore theo user vẫn do [TransactionRepositoryImpl] khi thêm/ghi.
 */
@Singleton
class RemoteRepository @Inject constructor(
    private val exchangeRepository: ExchangeRepository,
    private val binanceApi: BinanceApi
) {

    suspend fun syncWithBackend() {
        runCatching { exchangeRepository.getRates("USD") }
            .onFailure { Log.w(TAG, "USD rates: ${it.message}") }
        runCatching { exchangeRepository.getRates("VND") }
            .onFailure { Log.w(TAG, "VND rates: ${it.message}") }

        runCatching {
            val price = binanceApi.getTickerPrice("PAXGUSDT").price?.toDoubleOrNull()
            if (price != null) {
                exchangeRepository.cachePaxgGoldUsdSpot(price)
                Log.d(TAG, "Gold spot (PAXG/USDT): $price")
            }
        }.onFailure { Log.w(TAG, "Gold spot: ${it.message}") }
    }

    private companion object {
        private const val TAG = "RemoteRepository"
    }
}
