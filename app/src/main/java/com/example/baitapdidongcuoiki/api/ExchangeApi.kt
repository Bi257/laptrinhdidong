package com.example.baitapdidongcuoiki.api

import retrofit2.http.GET
import retrofit2.http.Query

interface ExchangeApi {

    /** Frankfurter: `?from=USD` → JSON { base, rates: { "VND": ... } } */
    @GET("latest")
    suspend fun getRates(
        @Query("from") from: String = "USD"
    ): ExchangeResponse
}