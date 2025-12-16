package com.example.paymentsystem.service

import com.example.paymentsystem.model.User
import com.example.paymentsystem.repository.UserRepository
import jakarta.annotation.PostConstruct
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,

    @Value("\${admin.username}") private val adminUsername: String,
    @Value("\${admin.password}") private val adminPassword: String,
    @Value("\${admin.email}") private val adminEmail: String,

    @Value("\${default.user.username}") private val defaultUsername: String,
    @Value("\${default.user.password}") private val defaultPassword: String,
    @Value("\${default.user.email}") private val defaultEmail: String
) : UserDetailsService {

    @PostConstruct
    fun initUsers() {
        if (userRepository.findByUsername(adminUsername) == null) {
            val admin = User(
                username = adminUsername,
                password = passwordEncoder.encode(adminPassword),
                email = adminEmail,
                roles = setOf("USER", "ADMIN")
            )
            userRepository.save(admin)
        }

        if (userRepository.findByUsername(defaultUsername) == null) {
            val user = User(
                username = defaultUsername,
                password = passwordEncoder.encode(defaultPassword),
                email = defaultEmail,
                roles = setOf("USER")
            )
            userRepository.save(user)
        }
    }

    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findByUsername(username)
            ?: throw UsernameNotFoundException("User $username not found")

        val authorities = user.roles.map { SimpleGrantedAuthority("ROLE_$it") }

        return org.springframework.security.core.userdetails.User
            .withUsername(user.username)
            .password(user.password)
            .authorities(authorities)
            .build()
    }

    fun findByUsername(username: String): User? =
        userRepository.findByUsername(username)
}