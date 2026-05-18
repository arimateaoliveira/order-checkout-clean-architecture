package com.example.checkout.controller.request;

import jakarta.validation.constraints.NotNull;

public record PagamentoRequest(
    @NotNull String pedidoId,
    @NotNull String metodo // CARTAO, PIX, BOLETO
) {}
