package com.example.checkout.application.usecase;

import com.example.checkout.application.dto.CriarPedidoInput;
import com.example.checkout.application.dto.CriarPedidoOutput;
import com.example.checkout.domain.model.Order;
import com.example.checkout.domain.model.OrderItem;
import com.example.checkout.domain.service.OrderDomainService;

import java.util.List;

/**
 * Caso de uso: Criar um novo pedido.
 *
 * SRP: Responsabilidade única — apenas orquestra a criação de pedido.
 * DIP: Depende da abstração OrderDomainService, não de detalhes de infraestrutura.
 */
public class CriarPedidoUseCase {

    private final OrderDomainService domainService;

    public CriarPedidoUseCase(OrderDomainService domainService) {
        this.domainService = domainService;
    }

    public CriarPedidoOutput executar(CriarPedidoInput input) {
        List<OrderItem> itens = input.itens().stream()
            .map(i -> new OrderItem(i.productId(), i.productName(), i.quantity(), i.unitPrice()))
            .toList();

        Order order = domainService.criarPedido(itens);

        return new CriarPedidoOutput(
            order.id(),
            order.items().stream()
                .map(i -> new CriarPedidoOutput.ItemOutput(
                    i.productId(), i.productName(), i.quantity(), i.unitPrice()))
                .toList(),
            order.total(),
            order.status().name(),
            order.createdAt()
        );
    }
}
