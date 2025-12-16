package com.example.paymentsystem.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime

@Document(collection = "payments")
data class Payment(
    @Id
    val id: String? = null,
    val bookingId: String,
    val userId: String,
    val provider: String,
    val providerPaymentId: String,
    val cardNumberLast4: String,
    var status: PaymentStatus = PaymentStatus.PENDING,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    var updatedAt: LocalDateTime = LocalDateTime.now()
)