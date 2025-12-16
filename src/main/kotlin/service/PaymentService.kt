package com.example.paymentsystem.service

import com.example.paymentsystem.dto.PaymentRequestDto
import com.example.paymentsystem.model.BookingStatus
import com.example.paymentsystem.model.Payment
import com.example.paymentsystem.model.PaymentStatus
import com.example.paymentsystem.repository.PaymentRepository
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class PaymentService(
    private val paymentRepository: PaymentRepository,
    private val bookingService: BookingService,
    private val providerService: PaymentProviderService
) {

    fun initiatePayment(request: PaymentRequestDto, userId: String): Payment {
        val booking = bookingService.getByToken(request.token)
            ?: throw IllegalArgumentException("Invalid or expired token")

        if (booking.userId != userId) {
            throw SecurityException("You can only pay for your own bookings")
        }

        if (booking.status != BookingStatus.NEW) {
            throw IllegalStateException("Booking is already paid or canceled")
        }

        val isRussia = request.countryCode.uppercase() == "RU"
        val provider = providerService.getProvider(isRussia)

        val providerPaymentId = provider.initiatePayment(
            amount = booking.amount,
            cardNumber = request.cardNumber,
            country = request.countryCode
        )

        val payment = Payment(
            bookingId = booking.id!!,
            userId = userId,
            provider = if (isRussia) "russian" else "international",
            providerPaymentId = providerPaymentId,
            cardNumberLast4 = request.cardNumber.takeLast(4),
            status = PaymentStatus.PENDING,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        return paymentRepository.save(payment)
    }

    fun getPaymentByBookingId(bookingId: String): Payment? =
        paymentRepository.findByBookingId(bookingId)

    /**
     * Вызывается из scheduler'а для проверки и обновления статуса одного платежа
     */
    fun checkAndUpdatePayment(paymentId: String) {
        val payment = paymentRepository.findById(paymentId).orElse(null) ?: return

        val provider = providerService.getProvider(payment.provider == "russian")

        val newStatus = provider.checkStatus(payment.providerPaymentId)

        if (payment.status != newStatus) {
            payment.status = newStatus
            payment.updatedAt = LocalDateTime.now()
            paymentRepository.save(payment)

            if (newStatus == PaymentStatus.SUCCESS) {
                bookingService.updateStatus(payment.bookingId, BookingStatus.PAID)
            } else if (newStatus == PaymentStatus.FAILED) {
            }
        }
    }

    fun getPendingPayments(): List<Payment> =
        paymentRepository.findAllByStatus(PaymentStatus.PENDING)
}