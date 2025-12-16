package com.example.paymentsystem.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime

@Document(collection = "bookings")
data class Booking(
    @Id
    val id: String? = null,
    val userId: String,
    val token: String,
    val amount: Double,
    val countryCode: String,
    val description: String? = null,
    var status: BookingStatus = BookingStatus.NEW,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    var updatedAt: LocalDateTime = LocalDateTime.now()
)