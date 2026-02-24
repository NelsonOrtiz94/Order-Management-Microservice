package org.example.application.usecase;

import org.example.application.port.out.DomainEventPublisher;
import org.example.application.port.out.OrderRepositoryPort;
import org.example.application.response.OrderResponse;
import org.example.domain.event.DomainEvent;
import org.example.domain.event.OrderCancelledEvent;
import org.example.domain.exception.InvalidOrderStateException;
import org.example.domain.exception.OrderNotFoundException;
import org.example.domain.model.Order;
import org.example.domain.model.OrderStatus;
import org.example.domain.model.Product;
import org.example.domain.valueobject.CustomerId;
import org.example.domain.valueobject.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CancelOrderServiceTest {

    private Map<String, Order> store;
    private OrderRepositoryPort fakeRepository;
    private List<DomainEvent> publishedEvents;
    private DomainEventPublisher fakePublisher;
    private CancelOrderService cancelOrderService;

    private Order buildOrder() {
        Order order = new Order(
                CustomerId.of("customer-002"),
                List.of(new Product("p1", "Mouse", Money.of(25.0)))
        );
        order.pullDomainEvents(); // limpiar eventos de creación
        return order;
    }

    @BeforeEach
    void setUp() {
        store = new HashMap<>();
        publishedEvents = new ArrayList<>();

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

        fakePublisher = events -> publishedEvents.addAll(events);

        cancelOrderService = new CancelOrderService(fakeRepository, fakePublisher);
    }

    @Test
    void shouldCancelOrderSuccessfully() {
        Order order = buildOrder();
        store.put(order.getId().getValue(), order);

        OrderResponse response = cancelOrderService.cancelOrder(order.getId().getValue());

        assertEquals(OrderStatus.CANCELLED, response.status());
        assertEquals(order.getId().getValue(), response.id());
    }

    @Test
    void shouldPublishOrderCancelledEvent() {
        Order order = buildOrder();
        store.put(order.getId().getValue(), order);

        cancelOrderService.cancelOrder(order.getId().getValue());

        assertEquals(1, publishedEvents.size());
        assertInstanceOf(OrderCancelledEvent.class, publishedEvents.get(0));

        OrderCancelledEvent event = (OrderCancelledEvent) publishedEvents.get(0);
        assertEquals(order.getId().getValue(), event.getOrderId());
        assertEquals("customer-002", event.getCustomerId());
    }

    @Test
    void shouldThrowWhenOrderNotFound() {
        assertThrows(OrderNotFoundException.class,
                () -> cancelOrderService.cancelOrder("non-existent-id"));
    }

    @Test
    void shouldThrowWhenCancellingAlreadyCancelledOrder() {
        Order order = buildOrder();
        order.cancel();
        order.pullDomainEvents(); // limpiar
        store.put(order.getId().getValue(), order);

        assertThrows(InvalidOrderStateException.class,
                () -> cancelOrderService.cancelOrder(order.getId().getValue()));
    }

    @Test
    void shouldThrowWhenCancellingConfirmedOrder() {
        Order order = buildOrder();
        order.confirm();
        order.pullDomainEvents(); // limpiar
        store.put(order.getId().getValue(), order);

        assertThrows(InvalidOrderStateException.class,
                () -> cancelOrderService.cancelOrder(order.getId().getValue()));
    }
}

