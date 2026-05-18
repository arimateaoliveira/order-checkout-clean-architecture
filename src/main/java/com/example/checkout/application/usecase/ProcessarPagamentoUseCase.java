package com.example.checkout.application.usecase;

import com.example.checkout.application.dto.ProcessarPagamentoInput;
import com.example.checkout.application.dto.ProcessarPagamentoOutput;
import com.example.checkout.domain.model.Payment;
import com.example.checkout.domain.model.PaymentMethod;
import com.example.checkout.domain.service.OrderDomainService;

/**
 * Caso de uso: Processar pagamento de um pedido.
 *
 * SRP: Responsabilidade única — apenas orquestra o processamento de pagamento.
 * OCP: Usa PagamentoGateway (interface) — novos métodos de pagamento são plugáveis sem alterar este código.
 * DIP: Depende de OrderDomainService (abstração de domínio), não de implementações concretas.
 */
public class ProcessarPagamentoUseCase {

    private final OrderDomainService domainService;

    public ProcessarPagamentoUseCase(OrderDomainService domainService) {
        this.domainService = domainService;
    }

    public ProcessarPagamentoOutput executar(ProcessarPagamentoInput input) {
        PaymentMethod metodo = PaymentMethod.valueOf(input.metodo().toUpperCase());
        Payment payment = domainService.processarPagamento(input.pedidoId(), metodo);

        return new ProcessarPagamentoOutput(
            payment.orderId(),
            payment.method().name(),
            payment.amount(),
            payment.status().name(),
            domainService.buscarPedido(input.pedidoId())
                .map(o -> o.status().name())
                .orElse("DESCONHECIDO"),
            payment.processedAt()
        );
    }
}
