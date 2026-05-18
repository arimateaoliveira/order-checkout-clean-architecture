package com.example.checkout.controller;

import com.example.checkout.application.dto.CriarPedidoInput;
import com.example.checkout.application.dto.CriarPedidoOutput;
import com.example.checkout.application.dto.ProcessarPagamentoInput;
import com.example.checkout.application.dto.ProcessarPagamentoOutput;
import com.example.checkout.application.usecase.CriarPedidoUseCase;
import com.example.checkout.application.usecase.ProcessarPagamentoUseCase;
import com.example.checkout.controller.request.CriarPedidoRequest;
import com.example.checkout.controller.request.PagamentoRequest;
import com.example.checkout.controller.response.PagamentoResponse;
import com.example.checkout.controller.response.PedidoResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final CriarPedidoUseCase criarPedidoUseCase;
    private final ProcessarPagamentoUseCase processarPagamentoUseCase;

    public PedidoController(CriarPedidoUseCase criarPedidoUseCase,
                            ProcessarPagamentoUseCase processarPagamentoUseCase) {
        this.criarPedidoUseCase = criarPedidoUseCase;
        this.processarPagamentoUseCase = processarPagamentoUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse criar(@Valid @RequestBody CriarPedidoRequest request) {
        CriarPedidoInput input = toInput(request);
        CriarPedidoOutput output = criarPedidoUseCase.executar(input);
        return toResponse(output);
    }

    @PostMapping("/pagamento")
    public PagamentoResponse pagar(@Valid @RequestBody PagamentoRequest request) {
        ProcessarPagamentoInput input = new ProcessarPagamentoInput(
            request.pedidoId(),
            request.metodo()
        );
        ProcessarPagamentoOutput output = processarPagamentoUseCase.executar(input);
        return new PagamentoResponse(
            output.pedidoId(),
            output.metodo(),
            output.valor(),
            output.statusPagamento(),
            output.statusPedido(),
            output.processadoEm()
        );
    }

    private CriarPedidoInput toInput(CriarPedidoRequest request) {
        var itens = request.itens().stream()
            .map(i -> new CriarPedidoInput.ItemInput(
                i.productId(), i.productName(), i.quantity(), i.unitPrice()))
            .toList();
        return new CriarPedidoInput(itens);
    }

    private PedidoResponse toResponse(CriarPedidoOutput output) {
        var itens = output.itens().stream()
            .map(i -> new PedidoResponse.ItemResponse(
                i.productId(), i.productName(), i.quantity(), i.unitPrice()))
            .toList();
        return new PedidoResponse(
            output.id(), itens, output.total(), output.status(), output.createdAt());
    }
}
