package com.example.checkout.application.dto;

public record ProcessarPagamentoInput(
    String pedidoId,
    String metodo // CARTAO, PIX, BOLETO
) {}
