package com.example.checkout.infrastructure.gateway;

import com.example.checkout.domain.model.Payment;
import com.example.checkout.domain.model.PaymentMethod;
import com.example.checkout.domain.port.PagamentoGateway;

public class PagamentoCartaoGateway implements PagamentoGateway {

    @Override
    public Payment processar(Payment payment) {
        // Simulação de processamento via operadora de cartão
        return payment.aprovar();
    }

    @Override
    public PaymentMethod metodoSuportado() {
        return PaymentMethod.CARTAO;
    }
}
