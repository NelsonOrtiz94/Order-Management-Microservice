package org.example.application.usecase;

import org.example.application.port.out.OrderRepositoryPort;
import org.example.application.response.OrderResponse;
import org.example.domain.exception.OrderNotFoundException;
import org.example.domain.model.Order;
import org.example.domain.model.OrderStatus;
import org.example.domain.model.Product;
import org.example.domain.valueobject.CustomerId;
import org.example.domain.valueobject.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GetOrderServiceTest {

    private Map<String, Order> store;
    private OrderRepositoryPort fakeRepository;
    private GetOrderService getOrderService;

    private Order buildOrder() {
        Order order = new Order(
                CustomerId.of("customer-003"),
                List.of(new Product("p1", "Keyboard", Money.of(75.0)))
        );
        order.pullDomainEvents(); // limpiar eventos de creación
        return order;
    }

    @BeforeEach
    void setUp() {
        store = new HashMap<>();

        fakeRepository = new OrderRepositoryPort() {
            @Override
            public Order save(Order order) {
                store.put(order.getId().getValue(), order);
                return order;
            }

            @Override
            public Optional<Order> findById(String id) {
                return Optional.ofNullable(store.get(id));
            }
        };

        getOrderService = new GetOrderService(fakeRepository);
    }

    @Test
    void shouldReturnOrderById() {
        Order order = buildOrder();
        store.put(order.getId().getValue(), order);

        OrderResponse response = getOrderService.getOrderById(order.getId().getValue());

        assertNotNull(response);
        assertEquals(order.getId().getValue(), response.id());
        assertEquals("customer-003", response.customerId());
        assertEquals(75.0, response.totalAmount());
        assertEquals(OrderStatus.CREATED, response.status());
    }

    @Test
    void shouldReturnCorrectProductDetails() {
        Order order = buildOrder();
        store.put(order.getId().getValue(), order);

        OrderResponse response = getOrderService.getOrderById(order.getId().getValue());

        assertEquals(1, response.products().size());
        assertEquals("p1", response.products().get(0).id());
        assertEquals("Keyboard", response.products().get(0).name());
        assertEquals(75.0, response.products().get(0).price());
    }

    @Test
    void shouldThrowWhenOrderNotFound() {
        assertThrows(OrderNotFoundException.class,
                () -> getOrderService.getOrderById("non-existent-id"));
    }

    @Test
    void shouldReturnConfirmedOrderStatus() {
        Order order = buildOrder();
        order.confirm();
        order.pullDomainEvents();
        store.put(order.getId().getValue(), order);

        OrderResponse response = getOrderService.getOrderById(order.getId().getValue());

        assertEquals(OrderStatus.CONFIRMED, response.status());
    }

    @Test
    void shouldReturnCancelledOrderStatus() {
        Order order = buildOrder();
        order.cancel();
        order.pullDomainEvents();
        store.put(order.getId().getValue(), order);

        OrderResponse response = getOrderService.getOrderById(order.getId().getValue());

        assertEquals(OrderStatus.CANCELLED, response.status());
    }
}

