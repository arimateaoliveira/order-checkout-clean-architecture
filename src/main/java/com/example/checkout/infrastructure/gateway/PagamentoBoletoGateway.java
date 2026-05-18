package com.example.checkout.infrastructure.gateway;

import com.example.checkout.domain.model.Payment;
import com.example.checkout.domain.model.PaymentMethod;
import com.example.checkout.domain.port.PagamentoGateway;

public class PagamentoBoletoGateway implements PagamentoGateway {

    @Override
    public Payment processar(Payment payment) {
        // Simulação de processamento via boleto (aprovação após emissão)
        return payment.aprovar();
    }

    @Override
    public PaymentMethod metodoSuportado() {
        return PaymentMethod.BOLETO;
    }
}
