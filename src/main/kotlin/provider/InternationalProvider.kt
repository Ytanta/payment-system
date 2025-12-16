package com.example.paymentsystem.provider

import com.example.paymentsystem.model.PaymentStatus
import org.springframework.stereotype.Component
import kotlin.random.Random

@Component
class InternationalProvider : PaymentProvider {
    private val storage = mutableMapOf<String, PaymentStatus>()

    override fun initiatePayment(amount: Double, cardNumber: String, country: String): String {
        val id = "int_${Random.nextLong(100000, 999999)}"
        val status = when (Random.nextInt(100)) {
            in 0..59 -> PaymentStatus.PENDING
            in 60..89 -> PaymentStatus.SUCCESS
            else -> PaymentStatus.FAILED
        }
        storage[id] = status
        return id
    }

    override fun checkStatus(providerPaymentId: String): PaymentStatus {
        val current = storage[providerPaymentId] ?: return PaymentStatus.FAILED
        if (current == PaymentStatus.PENDING && Random.nextBoolean()) {
            storage[providerPaymentId] = if (Random.nextBoolean()) PaymentStatus.SUCCESS else PaymentStatus.FAILED
        }
        return storage[providerPaymentId]!!
    }
}