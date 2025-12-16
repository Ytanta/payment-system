package com.example.paymentsystem.dto

data class PaymentRequestDto(
    val token: String,
    val cardNumber: String,
    val countryCode: String = "RU"
)