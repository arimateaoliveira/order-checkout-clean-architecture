package com.example.checkout.application;

import com.example.checkout.application.dto.ProcessarPagamentoInput;
import com.example.checkout.application.dto.ProcessarPagamentoOutput;
import com.example.checkout.application.usecase.ProcessarPagamentoUseCase;
import com.example.checkout.domain.model.Order;
import com.example.checkout.domain.model.OrderItem;
import com.example.checkout.domain.model.Payment;
import com.example.checkout.domain.model.PaymentMethod;
import com.example.checkout.domain.service.OrderDomainService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProcessarPagamentoUseCaseTest {

    private final OrderDomainService domainService = mock(OrderDomainService.class);
    private final ProcessarPagamentoUseCase useCase = new ProcessarPagamentoUseCase(domainService);

    @Test
    @DisplayName("Deve processar pagamento PIX com sucesso")
    void deveProcessarPagamentoPix() {
        String pedidoId = "pedido-123";
        Payment payment = new Payment(pedidoId, PaymentMethod.PIX, new BigDecimal("200.00")).aprovar();

        Order order = mock(Order.class);
        when(order.status()).thenReturn(com.example.checkout.domain.model.OrderStatus.PAGO);

        when(domainService.processarPagamento(pedidoId, PaymentMethod.PIX)).thenReturn(payment);
        when(domainService.buscarPedido(pedidoId)).thenReturn(Optional.of(order));

        ProcessarPagamentoOutput output = useCase.executar(
            new ProcessarPagamentoInput(pedidoId, "PIX"));

        assertEquals(pedidoId, output.pedidoId());
        assertEquals("PIX", output.metodo());
        assertEquals(new BigDecimal("200.00"), output.valor());
        assertEquals("APROVADO", output.statusPagamento());
        assertEquals("PAGO", output.statusPedido());
    }

    @Test
    @DisplayName("Deve propagar exceção de pedido inexistente")
    void devePropagarExcecaoPedidoInexistente() {
        when(domainService.processarPagamento(any(), any()))
            .thenThrow(new IllegalArgumentException("Pedido não encontrado"));

        assertThrows(IllegalArgumentException.class,
            () -> useCase.executar(new ProcessarPagamentoInput("x", "CARTAO")));
    }
}
