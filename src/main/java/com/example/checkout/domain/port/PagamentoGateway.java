package com.example.checkout.domain.port;

import com.example.checkout.domain.model.Payment;
import com.example.checkout.domain.model.PaymentMethod;

public interface PagamentoGateway {
    Payment processar(Payment payment);
    PaymentMethod metodoSuportado();
}
