package com.example.checkout.controller;

import com.example.checkout.application.dto.CriarPedidoInput;
import com.example.checkout.application.dto.CriarPedidoOutput;
import com.example.checkout.application.dto.ProcessarPagamentoInput;
import com.example.checkout.application.dto.ProcessarPagamentoOutput;
import com.example.checkout.application.usecase.CriarPedidoUseCase;
import com.example.checkout.application.usecase.ProcessarPagamentoUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PedidoController.class)
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CriarPedidoUseCase criarPedidoUseCase;

    @MockitoBean
    private ProcessarPagamentoUseCase processarPagamentoUseCase;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/pedidos deve retornar 201 com pedido criado")
    void deveCriarPedido() throws Exception {
        CriarPedidoOutput output = new CriarPedidoOutput(
            "abc-123",
            List.of(new CriarPedidoOutput.ItemOutput("p1", "Teclado", 1, new BigDecimal("299.90"))),
            new BigDecimal("299.90"),
            "CRIADO",
            Instant.now()
        );
        when(criarPedidoUseCase.executar(any(CriarPedidoInput.class))).thenReturn(output);

        String body = """
            {"itens":[{"productId":"p1","productName":"Teclado","quantity":1,"unitPrice":299.90}]}""";

        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("abc-123"))
            .andExpect(jsonPath("$.total").value(299.90))
            .andExpect(jsonPath("$.status").value("CRIADO"));
    }

    @Test
    @DisplayName("POST /api/pedidos com body inválido deve retornar 400")
    void deveRejeitarBodyInvalido() throws Exception {
        String body = """
            {"itens":[]}""";

        mockMvc.perform(post("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/pedidos/pagamento deve processar pagamento")
    void deveProcessarPagamento() throws Exception {
        ProcessarPagamentoOutput output = new ProcessarPagamentoOutput(
            "abc-123", "PIX", new BigDecimal("299.90"), "APROVADO", "PAGO", Instant.now()
        );
        when(processarPagamentoUseCase.executar(any(ProcessarPagamentoInput.class)))
            .thenReturn(output);

        String body = """
            {"pedidoId":"abc-123","metodo":"PIX"}""";

        mockMvc.perform(post("/api/pedidos/pagamento")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.metodo").value("PIX"))
            .andExpect(jsonPath("$.statusPagamento").value("APROVADO"))
            .andExpect(jsonPath("$.statusPedido").value("PAGO"));
    }
}
