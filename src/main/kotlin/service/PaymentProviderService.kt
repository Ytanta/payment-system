package com.example.paymentsystem.service

import com.example.paymentsystem.provider.PaymentProvider
import org.springframework.stereotype.Service

@Service
class PaymentProviderService(
    private val russianProvider: PaymentProvider,
    private val internationalProvider: PaymentProvider
) {

    fun getProvider(isRussia: Boolean): PaymentProvider {
        return if (isRussia) russianProvider else internationalProvider
    }
}