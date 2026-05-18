package com.example.checkout.controller.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record CriarPedidoRequest(
    @NotEmpty List<@Valid ItemRequest> itens
) {

    public record ItemRequest(
        @NotNull String productId,
        @NotNull String productName,
        @Positive int quantity,
        @NotNull @Positive BigDecimal unitPrice
    ) {}
}
