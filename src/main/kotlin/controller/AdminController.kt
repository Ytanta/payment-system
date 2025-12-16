package com.example.paymentsystem.controller

import com.example.paymentsystem.model.Booking
import com.example.paymentsystem.model.Payment
import com.example.paymentsystem.repository.BookingRepository
import com.example.paymentsystem.repository.PaymentRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
class AdminController(
    private val bookingRepository: BookingRepository,
    private val paymentRepository: PaymentRepository
) {

    @GetMapping("/bookings")
    fun getAllBookings(pageable: Pageable): ResponseEntity<Page<Booking>> {
        val bookings = bookingRepository.findAll(pageable)
        return ResponseEntity.ok(bookings)
    }

    @GetMapping("/payments")
    fun getAllPayments(pageable: Pageable): ResponseEntity<Page<Payment>> {
        val payments = paymentRepository.findAll(pageable)
        return ResponseEntity.ok(payments)
    }
}