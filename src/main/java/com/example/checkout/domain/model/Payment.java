package com.example.checkout.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

public record Payment(
    String orderId,
    PaymentMethod method,
    BigDecimal amount,
    PaymentStatus status,
    Instant processedAt
) {

    public Payment(String orderId, PaymentMethod method, BigDecimal amount) {
        this(orderId, method, amount, PaymentStatus.PENDENTE, null);
    }

    public Payment aprovar() {
        return new Payment(orderId, method, amount, PaymentStatus.APROVADO, Instant.now());
    }

    public Payment recusar() {
        return new Payment(orderId, method, amount, PaymentStatus.RECUSADO, Instant.now());
    }

    public Payment processando() {
        return new Payment(orderId, method, amount, PaymentStatus.PROCESSANDO, Instant.now());
    }
}
