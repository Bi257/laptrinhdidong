package com.example.baitapdidongcuoiki.data.remote.dto

data class ExchangeRateDto(
    val base: String,     // ví dụ: USD
    val target: String,   // ví dụ: VND
    val rate: Double      // tỷ giá
)