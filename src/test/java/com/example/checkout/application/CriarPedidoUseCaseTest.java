package com.example.checkout.application;

import com.example.checkout.application.dto.CriarPedidoInput;
import com.example.checkout.application.dto.CriarPedidoOutput;
import com.example.checkout.application.usecase.CriarPedidoUseCase;
import com.example.checkout.domain.model.Order;
import com.example.checkout.domain.model.OrderItem;
import com.example.checkout.domain.service.OrderDomainService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CriarPedidoUseCaseTest {

    private final OrderDomainService domainService = mock(OrderDomainService.class);
    private final CriarPedidoUseCase useCase = new CriarPedidoUseCase(domainService);

    @Test
    @DisplayName("Deve criar pedido e retornar output com dados corretos")
    void deveCriarPedidoComSucesso() {
        CriarPedidoInput input = new CriarPedidoInput(List.of(
            new CriarPedidoInput.ItemInput("p1", "Teclado Mecânico", 1, new BigDecimal("299.90")),
            new CriarPedidoInput.ItemInput("p2", "Mouse", 2, new BigDecimal("149.90"))));

        Order order = new Order(List.of(
            new OrderItem("p1", "Teclado Mecânico", 1, new BigDecimal("299.90")),
            new OrderItem("p2", "Mouse", 2, new BigDecimal("149.90"))));

        when(domainService.criarPedido(anyList())).thenReturn(order);

        CriarPedidoOutput output = useCase.executar(input);

        assertNotNull(output.id());
        assertEquals(2, output.itens().size());
        assertEquals(new BigDecimal("599.70"), output.total());
        assertEquals("CRIADO", output.status());
    }
}
