package com.example.paymentsystem.provider

import com.example.paymentsystem.model.PaymentStatus

interface PaymentProvider {
    fun initiatePayment(amount: Double, cardNumber: String, country: String): String
    fun checkStatus(providerPaymentId: String): PaymentStatus
}