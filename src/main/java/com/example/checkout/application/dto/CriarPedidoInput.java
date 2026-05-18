package com.example.checkout.application.dto;

import java.math.BigDecimal;
import java.util.List;

public record CriarPedidoInput(
    List<ItemInput> itens
) {

    public record ItemInput(
        String productId,
        String productName,
        int quantity,
        BigDecimal unitPrice
    ) {}
}
