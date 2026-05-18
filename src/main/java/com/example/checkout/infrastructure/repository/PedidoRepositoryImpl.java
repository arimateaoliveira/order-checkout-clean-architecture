package com.example.checkout.infrastructure.repository;

import com.example.checkout.domain.model.Order;
import com.example.checkout.domain.port.PedidoRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class PedidoRepositoryImpl implements PedidoRepository {

    private final Map<String, Order> store = new ConcurrentHashMap<>();

    @Override
    public Order salvar(Order order) {
        store.put(order.id(), order);
        return order;
    }

    @Override
    public Optional<Order> buscarPorId(String id) {
        return Optional.ofNullable(store.get(id));
    }
}
