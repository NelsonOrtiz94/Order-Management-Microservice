package org.example.application.usecase;

import org.example.application.port.out.DomainEventPublisher;
import org.example.application.port.out.OrderRepositoryPort;
import org.example.application.response.OrderResponse;
import org.example.domain.event.DomainEvent;
import org.example.domain.event.OrderConfirmedEvent;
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

class ConfirmOrderServiceTest {

    private Map<String, Order> store;
    private OrderRepositoryPort fakeRepository;
    private List<DomainEvent> publishedEvents;
    private DomainEventPublisher fakePublisher;
    private ConfirmOrderService confirmOrderService;

    private Order buildOrder() {
        Order order = new Order(
                CustomerId.of("customer-001"),
                List.of(new Product("p1", "Laptop", Money.of(1500.0)))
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

        confirmOrderService = new ConfirmOrderService(fakeRepository, fakePublisher);
    }

    @Test
    void shouldConfirmOrderSuccessfully() {
        Order order = buildOrder();
        store.put(order.getId().getValue(), order);

        OrderResponse response = confirmOrderService.confirmOrder(order.getId().getValue());

        assertEquals(OrderStatus.CONFIRMED, response.status());
        assertEquals(order.getId().getValue(), response.id());
    }

    @Test
    void shouldPublishOrderConfirmedEvent() {
        Order order = buildOrder();
        store.put(order.getId().getValue(), order);

        confirmOrderService.confirmOrder(order.getId().getValue());

        assertEquals(1, publishedEvents.size());
        assertInstanceOf(OrderConfirmedEvent.class, publishedEvents.get(0));

        OrderConfirmedEvent event = (OrderConfirmedEvent) publishedEvents.get(0);
        assertEquals(order.getId().getValue(), event.getOrderId());
        assertEquals("customer-001", event.getCustomerId());
    }

    @Test
    void shouldThrowWhenOrderNotFound() {
        assertThrows(OrderNotFoundException.class,
                () -> confirmOrderService.confirmOrder("non-existent-id"));
    }

    @Test
    void shouldThrowWhenConfirmingAlreadyConfirmedOrder() {
        Order order = buildOrder();
        order.confirm();
        order.pullDomainEvents(); // limpiar
        store.put(order.getId().getValue(), order);

        assertThrows(InvalidOrderStateException.class,
                () -> confirmOrderService.confirmOrder(order.getId().getValue()));
    }

    @Test
    void shouldThrowWhenConfirmingCancelledOrder() {
        Order order = buildOrder();
        order.cancel();
        order.pullDomainEvents(); // limpiar
        store.put(order.getId().getValue(), order);

        assertThrows(InvalidOrderStateException.class,
                () -> confirmOrderService.confirmOrder(order.getId().getValue()));
    }
}

