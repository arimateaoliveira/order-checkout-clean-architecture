package com.example.checkout.domain;

import com.example.checkout.domain.model.Order;
import com.example.checkout.domain.model.OrderItem;
import com.example.checkout.domain.model.Payment;
import com.example.checkout.domain.model.PaymentMethod;
import com.example.checkout.domain.port.PagamentoGateway;
import com.example.checkout.domain.port.PedidoRepository;
import com.example.checkout.domain.service.OrderDomainService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderDomainServiceTest {

    private PedidoRepository repository;
    private PagamentoGateway cartaoGateway;
    private PagamentoGateway pixGateway;
    private OrderDomainService service;

    @BeforeEach
    void setUp() {
        repository = mock(PedidoRepository.class);
        cartaoGateway = mock(PagamentoGateway.class);
        pixGateway = mock(PagamentoGateway.class);
        service = new OrderDomainService(repository, List.of(cartaoGateway, pixGateway));
    }

    @Test
    @DisplayName("Deve criar um pedido com sucesso")
    void deveCriarPedido() {
        when(repository.salvar(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order order = service.criarPedido(List.of(
            new OrderItem("p1", "Produto 1", 2, new BigDecimal("50.00"))));

        assertNotNull(order.id());
        assertEquals(new BigDecimal("100.00"), order.total());
        assertEquals("CRIADO", order.status().name());
        verify(repository).salvar(any(Order.class));
    }

    @Test
    @DisplayName("Deve processar pagamento via cartão com sucesso")
    void deveProcessarPagamentoCartao() {
        Order order = new Order(List.of(
            new OrderItem("p1", "Produto 1", 1, new BigDecimal("150.00"))));
        when(repository.buscarPorId(order.id())).thenReturn(Optional.of(order));
        when(repository.salvar(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cartaoGateway.metodoSuportado()).thenReturn(PaymentMethod.CARTAO);
        when(cartaoGateway.processar(any(Payment.class)))
            .thenAnswer(inv -> ((Payment) inv.getArgument(0)).aprovar());

        Payment result = service.processarPagamento(order.id(), PaymentMethod.CARTAO);

        assertEquals("APROVADO", result.status().name());
        assertEquals(PaymentMethod.CARTAO, result.method());
        assertEquals(new BigDecimal("150.00"), result.amount());
    }

    @Test
    @DisplayName("Deve lançar exceção ao processar pagamento com pedido inexistente")
    void deveLancarExcecaoParaPedidoInexistente() {
        when(repository.buscarPorId("inexistente")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
            () -> service.processarPagamento("inexistente", PaymentMethod.CARTAO));
    }

    @Test
    @DisplayName("Deve lançar exceção ao processar pagamento com método não suportado")
    void deveLancarExcecaoParaMetodoNaoSuportado() {
        Order order = new Order(List.of(
            new OrderItem("p1", "Produto 1", 1, new BigDecimal("10.00"))));
        when(repository.buscarPorId(order.id())).thenReturn(Optional.of(order));
        when(cartaoGateway.metodoSuportado()).thenReturn(PaymentMethod.CARTAO);
        when(pixGateway.metodoSuportado()).thenReturn(PaymentMethod.PIX);

        assertThrows(IllegalArgumentException.class,
            () -> service.processarPagamento(order.id(), PaymentMethod.BOLETO));
    }
}
