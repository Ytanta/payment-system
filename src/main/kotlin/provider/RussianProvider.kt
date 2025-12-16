package com.example.paymentsystem.provider

import com.example.paymentsystem.model.PaymentStatus
import org.springframework.stereotype.Component
import kotlin.random.Random

@Component
class RussianProvider : PaymentProvider {
    private val storage = mutableMapOf<String, PaymentStatus>()

    override fun initiatePayment(amount: Double, cardNumber: String, country: String): String {
        val id = "ru_${Random.nextLong(100000, 999999)}"
        val status = if (Random.nextInt(100) < 85) PaymentStatus.SUCCESS else PaymentStatus.FAILED
        storage[id] = status
        return id
    }

    override fun checkStatus(providerPaymentId: String): PaymentStatus {
        return storage[providerPaymentId] ?: PaymentStatus.FAILED
    }
}