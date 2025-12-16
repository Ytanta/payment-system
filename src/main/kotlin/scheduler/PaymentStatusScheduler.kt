package com.example.paymentsystem.scheduler

import com.example.paymentsystem.service.PaymentService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class PaymentScheduler(
    private val paymentService: PaymentService
) {

    private val log = LoggerFactory.getLogger(PaymentScheduler::class.java)

    /**
     * Задача запускается каждые 5 минут
     * Проверяет все платежи со статусом PENDING
     */
    @Scheduled(fixedRate = 300000) // 300 000 мс = 5 минут
    fun checkPendingPayments() {
        log.info("Starting scheduled check for pending payments")

        val pendingPayments = paymentService.getPendingPayments()

        if (pendingPayments.isEmpty()) {
            log.info("No pending payments found")
            return
        }

        log.info("Found ${pendingPayments.size} pending payments to check")

        pendingPayments.forEach { payment ->
            try {
                paymentService.checkAndUpdatePayment(payment.id!!)
            } catch (e: Exception) {
                log.error("Error updating payment ${payment.id}", e)
            }
        }

        log.info("Scheduled payment check completed")
    }
}