package com.example.checkout.controller.response;

import java.math.BigDecimal;
import java.time.Instant;

public record PagamentoResponse(
    String pedidoId,
    String metodo,
    BigDecimal valor,
    String statusPagamento,
    String statusPedido,
    Instant processadoEm
) {}
