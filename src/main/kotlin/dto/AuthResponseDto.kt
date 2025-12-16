    package com.example.paymentsystem.dto

    data class AuthResponseDto(
        val token: String,
        val username: String,
        val roles: Set<String>
    )