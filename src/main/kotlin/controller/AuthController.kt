package com.example.paymentsystem.controller

import com.example.paymentsystem.dto.AuthRequestDto
import com.example.paymentsystem.dto.AuthResponseDto
import com.example.paymentsystem.security.JwtTokenProvider
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val jwtTokenProvider: JwtTokenProvider
) {

    @PostMapping("/login")
    fun login(@RequestBody request: AuthRequestDto): ResponseEntity<AuthResponseDto> {
        val authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(request.username, request.password)
        )

        SecurityContextHolder.getContext().authentication = authentication

        val token = jwtTokenProvider.generateToken(authentication)
        val user = authentication.principal as org.springframework.security.core.userdetails.User

        return ResponseEntity.ok(
            AuthResponseDto(
                token = token,
                username = user.username,
                roles = user.authorities.map { it.authority }.toSet()
            )
        )
    }
}