package com.makemytrip.demo.dto;

public record ConfirmPaymentRequest(
        String razorpayOrderId,
        String razorpayPaymentId,
        String razorpaySignature,
        Boolean demoPayment
) {
}
