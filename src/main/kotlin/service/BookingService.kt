package com.example.paymentsystem.service

import com.example.paymentsystem.dto.BookingRequestDto
import com.example.paymentsystem.model.Booking
import com.example.paymentsystem.model.BookingStatus
import com.example.paymentsystem.repository.BookingRepository
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.util.UUID

@Service
class BookingService(
    private val bookingRepository: BookingRepository
) {

    /**
     * Создаёт новое бронирование для авторизованного пользователя
     */
    fun createBooking(request: BookingRequestDto, userId: String): Booking {
        val token = UUID.randomUUID().toString()  // Уникальный токен для оплаты

        val booking = Booking(
            userId = userId,
            token = token,
            amount = request.amount,
            countryCode = request.countryCode.uppercase(),
            description = request.description,
            status = BookingStatus.NEW,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        return bookingRepository.save(booking)
    }

    /**
     * Поиск бронирования по токену (для оплаты)
     */
    fun getByToken(token: String): Booking? =
        bookingRepository.findByToken(token)

    /**
     * Получить все бронирования текущего пользователя
     */
    fun getMyBookings(userId: String): List<Booking> =
        bookingRepository.findAllByUserId(userId)

    /**
     * Получить бронирование по ID с проверкой владельца
     */
    fun getByIdAndUser(id: String, userId: String): Booking? {
        val booking = bookingRepository.findById(id).orElse(null) ?: return null
        return if (booking.userId == userId) booking else null
    }

    /**
     * Отмена бронирования (только если статус NEW)
     */
    fun cancelBooking(bookingId: String, userId: String) {
        val booking = getByIdAndUser(bookingId, userId)
            ?: throw IllegalArgumentException("Booking not found or not yours")

        if (booking.status != BookingStatus.NEW) {
            throw IllegalStateException("Only NEW bookings can be canceled")
        }

        booking.status = BookingStatus.CANCELED
        booking.updatedAt = LocalDateTime.now()
        bookingRepository.save(booking)
    }

    /**
     * Обновление статуса бронирования (вызывается из PaymentService)
     */
    fun updateStatus(bookingId: String, newStatus: BookingStatus) {
        val booking = bookingRepository.findById(bookingId).orElse(null)
            ?: return

        booking.status = newStatus
        booking.updatedAt = LocalDateTime.now()
        bookingRepository.save(booking)
    }
}