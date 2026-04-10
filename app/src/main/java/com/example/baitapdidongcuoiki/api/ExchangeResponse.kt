package com.example.baitapdidongcuoiki.api

data class ExchangeResponse(
    val base: String,
    val rates: Map<String, Double>
)