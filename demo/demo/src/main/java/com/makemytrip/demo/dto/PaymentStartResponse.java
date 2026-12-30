package com.makemytrip.demo.dto;

import com.makemytrip.demo.models.PaymentMode;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentStartResponse(
        String bookingId,
        String reference,
        PaymentMode mode,
        String label,
        String orderId,
        String keyId,
        long amountInPaise,
        BigDecimal amount,
        String currency,
        Instant holdExpiresAt
) {
}
