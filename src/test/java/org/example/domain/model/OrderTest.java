package org.example.domain.model;

import org.example.domain.event.DomainEvent;
import org.example.domain.event.OrderCancelledEvent;
import org.example.domain.event.OrderConfirmedEvent;
import org.example.domain.event.OrderCreatedEvent;
import org.example.domain.exception.InvalidOrderStateException;
import org.example.domain.valueobject.CustomerId;
import org.example.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private List<Product> oneProduct() {
        return List.of(new Product("p1", "Laptop", Money.of(1500.0)));
    }

    private CustomerId customer() {
        return CustomerId.of("customer-1");
    }

    @Test
    void shouldCreateOrderWithStatusCreated() {
        Order order = new Order(customer(), oneProduct());
        assertEquals(OrderStatus.CREATED, order.getStatus());
    }

    @Test
    void shouldCalculateTotalAutomatically() {
        List<Product> products = List.of(
                new Product("p1", "Laptop", Money.of(1500.0)),
                new Product("p2", "Mouse", Money.of(25.0))
        );
        Order order = new Order(customer(), products);
        assertEquals(Money.of(1525.0), order.getTotalAmount());
    }

    @Test
    void shouldConfirmOrderWhenCreated() {
        Order order = new Order(customer(), oneProduct());
        order.confirm();
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void shouldCancelOrderWhenCreated() {
        Order order = new Order(customer(), oneProduct());
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void shouldThrowWhenConfirmingAlreadyConfirmedOrder() {
        Order order = new Order(customer(), oneProduct());
        order.confirm();
        assertThrows(InvalidOrderStateException.class, order::confirm);
    }

    @Test
    void shouldThrowWhenCancellingAlreadyCancelledOrder() {
        Order order = new Order(customer(), oneProduct());
        order.cancel();
        assertThrows(InvalidOrderStateException.class, order::cancel);
    }

    @Test
    void shouldThrowWhenCreatingOrderWithNoProducts() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order(customer(), List.of()));
    }

    @Test
    void shouldThrowWhenCreatingOrderWithNullCustomerId() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order(null, oneProduct()));
    }

    @Test
    void shouldMoneyNotBeNegative() {
        assertThrows(IllegalArgumentException.class, () -> Money.of(-10.0));
    }

    @Test
    void shouldCustomerIdNotBeBlank() {
        assertThrows(IllegalArgumentException.class, () -> CustomerId.of("  "));
    }

    // ── Tests de Eventos de Dominio ──────────────────────────────────────────

    @Test
    void shouldRegisterOrderCreatedEventOnCreation() {
        Order order = new Order(customer(), oneProduct());

        List<DomainEvent> events = order.pullDomainEvents();

        assertEquals(1, events.size());
        assertInstanceOf(OrderCreatedEvent.class, events.get(0));

        OrderCreatedEvent event = (OrderCreatedEvent) events.get(0);
        assertEquals(order.getId().getValue(), event.getOrderId());
        assertEquals("customer-1", event.getCustomerId());
    }

    @Test
    void shouldRegisterOrderConfirmedEventOnConfirm() {
        Order order = new Order(customer(), oneProduct());
        order.pullDomainEvents(); // limpiar evento de creación

        order.confirm();
        List<DomainEvent> events = order.pullDomainEvents();

        assertEquals(1, events.size());
        assertInstanceOf(OrderConfirmedEvent.class, events.get(0));
    }

    @Test
    void shouldRegisterOrderCancelledEventOnCancel() {
        Order order = new Order(customer(), oneProduct());
        order.pullDomainEvents(); // limpiar evento de creación

        order.cancel();
        List<DomainEvent> events = order.pullDomainEvents();

        assertEquals(1, events.size());
        assertInstanceOf(OrderCancelledEvent.class, events.get(0));
    }

    @Test
    void shouldClearEventsAfterPull() {
        Order order = new Order(customer(), oneProduct());
        order.pullDomainEvents(); // primera lectura

        List<DomainEvent> secondPull = order.pullDomainEvents();

        assertTrue(secondPull.isEmpty());
    }
}
