package com.example.checkout.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProcessarPagamentoOutput(
    String pedidoId,
    String metodo,
    BigDecimal valor,
    String statusPagamento,
    String statusPedido,
    Instant processadoEm
) {}
