package com.example.baitapdidongcuoiki.data.repository

import com.example.baitapdidongcuoiki.api.ExchangeApi
import com.example.baitapdidongcuoiki.api.ExchangeResponse
import com.example.baitapdidongcuoiki.data.local.ExchangeRateDao
import com.example.baitapdidongcuoiki.data.local.ExchangeRateEntity
import com.google.gson.Gson

class ExchangeRepository(
    private val api: ExchangeApi,
    private val dao: ExchangeRateDao
) {

    private val gson = Gson()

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

            // ===== 3. LOAD CACHE =====
            val cached = dao.getRates(base)

            if (cached != null) {
                gson.fromJson(cached.ratesJson, ExchangeResponse::class.java)
            } else {
                throw e
            }
        }
    }
}