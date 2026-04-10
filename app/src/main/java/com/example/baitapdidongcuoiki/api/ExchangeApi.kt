package com.example.baitapdidongcuoiki.api

import retrofit2.http.GET
import retrofit2.http.Query

interface ExchangeApi {

    // giữ logic cũ
    @GET("latest")
    suspend fun getRates(
        @Query("base") base: String = "USD"
    ): ExchangeResponse
}