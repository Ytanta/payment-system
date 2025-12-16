package com.example.paymentsystem.repository

import com.example.paymentsystem.model.Booking
import com.example.paymentsystem.model.BookingStatus
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface BookingRepository : MongoRepository<Booking, String> {
    fun findByToken(token: String): Booking?
    fun findAllByUserId(userId: String): List<Booking>
    fun findAllByStatus(status: BookingStatus): List<Booking>
}