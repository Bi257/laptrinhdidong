package com.example.baitapdidongcuoiki.data.repository

import com.example.baitapdidongcuoiki.api.ExchangeApi
import com.example.baitapdidongcuoiki.api.ExchangeResponse
import com.example.baitapdidongcuoiki.data.local.ExchangeRateDao
import com.example.baitapdidongcuoiki.data.local.ExchangeRateEntity
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExchangeRepository @Inject constructor(
    private val api: ExchangeApi,
    private val dao: ExchangeRateDao
) {

    private val gson = Gson()

    /**
     * Số VND cho 1 USD (Frankfurter, base USD → rates["VND"]).
     */
    suspend fun getUsdToVndRate(): Double {
        val resp = getRates("USD")
        return resp.rates["VND"]
            ?: throw IllegalStateException("API không trả về tỷ giá VND cho USD")
    }

    suspend fun getRates(base: String): ExchangeResponse {

        return try {
            // ===== 1. CALL API =====
            val response = api.getRates(base)

            // ===== 2. SAVE DB =====
            dao.insert(
                ExchangeRateEntity(
                    base = base,
                    ratesJson = gson.toJson(response),
                    timestamp = System.currentTimeMillis()
                )
            )

            response

        } catch (e: Exception) {
            val cached = dao.getRates(base)
            if (cached != null) {
                try {
                    return gson.fromJson(cached.ratesJson, ExchangeResponse::class.java)
                } catch (_: JsonSyntaxException) {
                    /* cache cũ / JSON lỗi — không dùng */
                }
            }
            throw e
        }
    }

    /** Lưu giá tham chiếu PAXG (USD/token, gần với USD/oz vàng). */
    suspend fun cachePaxgGoldUsdSpot(usdPerToken: Double) {
        dao.insert(
            ExchangeRateEntity(
                base = "GOLD_PAXG_USD",
                ratesJson = gson.toJson(mapOf("USD" to usdPerToken)),
                timestamp = System.currentTimeMillis()
            )
        )
    }
}