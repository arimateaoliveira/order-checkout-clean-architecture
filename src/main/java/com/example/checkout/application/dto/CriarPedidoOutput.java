package com.example.checkout.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CriarPedidoOutput(
    String id,
    List<ItemOutput> itens,
    BigDecimal total,
    String status,
    Instant createdAt
) {

    public record ItemOutput(
        String productId,
        String productName,
        int quantity,
        BigDecimal unitPrice
    ) {}
}
