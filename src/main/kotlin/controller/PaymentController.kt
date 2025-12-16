package com.example.paymentsystem.controller

import com.example.paymentsystem.dto.PaymentRequestDto
import com.example.paymentsystem.model.Payment
import com.example.paymentsystem.service.PaymentService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/payments")
class PaymentController(
    private val paymentService: PaymentService
) {

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    fun initiatePayment(
        @Valid @RequestBody request: PaymentRequestDto,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<Payment> {
        val userId = userDetails.username
        val payment = paymentService.initiatePayment(request, userId)
        return ResponseEntity.ok(payment)
    }

    @GetMapping("/booking/{bookingId}")
    fun getPaymentByBooking(@PathVariable bookingId: String): ResponseEntity<Payment> {
        val payment = paymentService.getPaymentByBookingId(bookingId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(payment)
    }
}