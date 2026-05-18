package com.example.checkout.infrastructure.gateway;

import com.example.checkout.domain.model.Payment;
import com.example.checkout.domain.model.PaymentMethod;
import com.example.checkout.domain.port.PagamentoGateway;

public class PagamentoPixGateway implements PagamentoGateway {

    @Override
    public Payment processar(Payment payment) {
        // Simulação de processamento via PIX (aprovação instantânea)
        return payment.aprovar();
    }

    @Override
    public PaymentMethod metodoSuportado() {
        return PaymentMethod.PIX;
    }
}
