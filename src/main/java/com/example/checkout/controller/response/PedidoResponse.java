package com.example.checkout.controller.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PedidoResponse(
    String id,
    List<ItemResponse> itens,
    BigDecimal total,
    String status,
    Instant createdAt
) {

    public record ItemResponse(
        String productId,
        String productName,
        int quantity,
        BigDecimal unitPrice
    ) {}
}
