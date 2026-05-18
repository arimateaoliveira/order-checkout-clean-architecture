package com.example.checkout.domain.service;

import com.example.checkout.domain.model.Order;
import com.example.checkout.domain.model.OrderItem;
import com.example.checkout.domain.model.OrderStatus;
import com.example.checkout.domain.model.Payment;
import com.example.checkout.domain.model.PaymentMethod;
import com.example.checkout.domain.port.PagamentoGateway;
import com.example.checkout.domain.port.PedidoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class OrderDomainService {

    private final PedidoRepository repository;
    private final List<PagamentoGateway> pagamentoGateways;

    public OrderDomainService(PedidoRepository repository, List<PagamentoGateway> pagamentoGateways) {
        this.repository = repository;
        this.pagamentoGateways = pagamentoGateways;
    }

    /**
     * Cria um novo pedido com os itens informados.
     *
     * SRP: Responsabilidade única — apenas lida com a criação de pedidos.
     * DIP: Depende de PedidoRepository (abstração), não de implementação concreta.
     */
    public Order criarPedido(List<OrderItem> itens) {
        Order order = new Order(itens);
        return repository.salvar(order);
    }

    /**
     * Processa o pagamento de um pedido existente.
     *
     * OCP: Aberto para extensão — novos métodos de pagamento são adicionados
     * implementando PagamentoGateway, sem alterar este método.
     *
     * LSP: Qualquer implementação de PagamentoGateway pode ser usada aqui
     * sem quebrar o comportamento.
     *
     * ISP: PagamentoGateway expõe apenas o necessário (processar + metodoSuportado).
     */
    public Payment processarPagamento(String pedidoId, PaymentMethod metodo) {
        Order order = repository.buscarPorId(pedidoId)
            .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado: " + pedidoId));

        order.iniciarPagamento(metodo);
        repository.salvar(order);

        PagamentoGateway gateway = selecionarGateway(metodo);
        Payment resultado = gateway.processar(order.payment());

        if (resultado.status().name().equals("APROVADO")) {
            order.confirmarPagamento();
        } else {
            order.recusarPagamento();
        }

        repository.salvar(order);
        return resultado;
    }

    private PagamentoGateway selecionarGateway(PaymentMethod metodo) {
        return pagamentoGateways.stream()
            .filter(g -> g.metodoSuportado() == metodo)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Método de pagamento não suportado: " + metodo));
    }

    public Optional<Order> buscarPedido(String id) {
        return repository.buscarPorId(id);
    }
}
