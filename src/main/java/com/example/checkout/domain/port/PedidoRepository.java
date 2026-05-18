package com.example.checkout.domain.port;

import com.example.checkout.domain.model.Order;
import java.util.Optional;

public interface PedidoRepository {
    Order salvar(Order order);
    Optional<Order> buscarPorId(String id);
}
