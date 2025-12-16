package com.example.paymentsystem.controller

import com.example.paymentsystem.dto.BookingRequestDto
import com.example.paymentsystem.model.Booking
import com.example.paymentsystem.service.BookingService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import java.net.URI

@RestController
@RequestMapping("/api/public/bookings")
class BookingController(
    private val bookingService: BookingService
) {

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    fun createBooking(
        @Valid @RequestBody request: BookingRequestDto,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<Booking> {
        val userId = userDetails.username
        val booking = bookingService.createBooking(request, userId)
        return ResponseEntity.created(URI.create("/api/public/bookings/${booking.id}"))
            .body(booking)
    }

    @GetMapping("/token/{token}")
    fun getByToken(
        @PathVariable token: String,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<Booking> {
        val booking = bookingService.getByToken(token)
            ?: return ResponseEntity.notFound().build()

        if (booking.userId != userDetails.username) {
            return ResponseEntity.status(403).build()
        }

        return ResponseEntity.ok(booking)
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    fun getMyBookings(@AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<List<Booking>> {
        val userId = userDetails.username
        val bookings = bookingService.getMyBookings(userId)
        return ResponseEntity.ok(bookings)
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    fun cancelBooking(
        @PathVariable id: String,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<Void> {
        val userId = userDetails.username
        bookingService.cancelBooking(id, userId)
        return ResponseEntity.noContent().build()
    }
}