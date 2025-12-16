package com.example.paymentsystem.repository

import com.example.paymentsystem.model.Payment
import com.example.paymentsystem.model.PaymentStatus
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface PaymentRepository : MongoRepository<Payment, String> {
    fun findByBookingId(bookingId: String): Payment?
    fun findAllByStatus(status: PaymentStatus): List<Payment>
    fun findAllByUserId(userId: String): List<Payment>
}