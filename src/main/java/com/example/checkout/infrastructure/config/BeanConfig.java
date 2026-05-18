package com.example.checkout.infrastructure.config;

import com.example.checkout.application.usecase.CriarPedidoUseCase;
import com.example.checkout.application.usecase.ProcessarPagamentoUseCase;
import com.example.checkout.domain.port.PagamentoGateway;
import com.example.checkout.domain.port.PedidoRepository;
import com.example.checkout.domain.service.OrderDomainService;
import com.example.checkout.infrastructure.gateway.PagamentoBoletoGateway;
import com.example.checkout.infrastructure.gateway.PagamentoCartaoGateway;
import com.example.checkout.infrastructure.gateway.PagamentoPixGateway;
import com.example.checkout.infrastructure.repository.PedidoRepositoryImpl;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class BeanConfig {

    @Bean
    PedidoRepository pedidoRepository() {
        return new PedidoRepositoryImpl();
    }

    @Bean
    PagamentoGateway pagamentoCartao() {
        return new PagamentoCartaoGateway();
    }

    @Bean
    PagamentoGateway pagamentoPix() {
        return new PagamentoPixGateway();
    }

    @Bean
    PagamentoGateway pagamentoBoleto() {
        return new PagamentoBoletoGateway();
    }

    @Bean
    OrderDomainService orderDomainService(PedidoRepository repository, List<PagamentoGateway> gateways) {
        return new OrderDomainService(repository, gateways);
    }

    @Bean
    CriarPedidoUseCase criarPedidoUseCase(OrderDomainService service) {
        return new CriarPedidoUseCase(service);
    }

    @Bean
    ProcessarPagamentoUseCase processarPagamentoUseCase(OrderDomainService service) {
        return new ProcessarPagamentoUseCase(service);
    }
}
