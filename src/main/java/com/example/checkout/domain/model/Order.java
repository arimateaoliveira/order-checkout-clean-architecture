package com.example.checkout.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Order {

    private final String id;
    private final List<OrderItem> items;
    private Payment payment;
    private OrderStatus status;
    private final Instant createdAt;

    public Order(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Pedido deve conter ao menos um item");
        }
        this.id = UUID.randomUUID().toString();
        this.items = new ArrayList<>(items);
        this.status = OrderStatus.CRIADO;
        this.createdAt = Instant.now();
    }

    public void iniciarPagamento(PaymentMethod method) {
        if (this.status != OrderStatus.CRIADO) {
            throw new IllegalStateException("Pagamento só pode ser iniciado para pedidos com status CRIADO");
        }
        this.payment = new Payment(this.id, method, total());
        this.status = OrderStatus.AGUARDANDO_PAGAMENTO;
    }

    public void confirmarPagamento() {
        if (this.status != OrderStatus.AGUARDANDO_PAGAMENTO) {
            throw new IllegalStateException("Somente pedidos AGUARDANDO_PAGAMENTO podem ser confirmados");
        }
        this.payment = this.payment.aprovar();
        this.status = OrderStatus.PAGO;
    }

    public void recusarPagamento() {
        if (this.status != OrderStatus.AGUARDANDO_PAGAMENTO) {
            throw new IllegalStateException("Somente pedidos AGUARDANDO_PAGAMENTO podem ser recusados");
        }
        this.payment = this.payment.recusar();
        this.status = OrderStatus.CANCELADO;
    }

    public BigDecimal total() {
        return items.stream()
            .map(i -> i.unitPrice().multiply(BigDecimal.valueOf(i.quantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String id() { return id; }
    public List<OrderItem> items() { return Collections.unmodifiableList(items); }
    public Payment payment() { return payment; }
    public OrderStatus status() { return status; }
    public Instant createdAt() { return createdAt; }
}
