package com.example.paymentsystem.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class BookingRequestDto(
    @field:NotNull(message = "Amount is required")
    @field:Min(0, message = "Amount must be positive")
    val amount: Double,

    @field:NotBlank(message = "Country code is required")
    val countryCode: String,

    val description: String? = null
)