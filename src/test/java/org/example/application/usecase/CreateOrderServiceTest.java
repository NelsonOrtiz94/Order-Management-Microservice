package org.example.application.usecase;

import org.example.application.command.CreateOrderCommand;
import org.example.application.port.out.DomainEventPublisher;
import org.example.application.port.out.OrderRepositoryPort;
import org.example.application.response.OrderResponse;
import org.example.domain.event.DomainEvent;
import org.example.domain.event.OrderCreatedEvent;
import org.example.domain.model.Order;
import org.example.domain.model.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CreateOrderServiceTest {

    private OrderRepositoryPort fakeRepository;
    private List<DomainEvent> publishedEvents;
    private DomainEventPublisher fakePublisher;
    private CreateOrderService createOrderService;

    @BeforeEach
    void setUp() {
        publishedEvents = new ArrayList<>();

        fakeRepository = new OrderRepositoryPort() {
            @Override
            public Order save(Order order) { return order; }

            @Override
            public Optional<Order> findById(String id) { return Optional.empty(); }
        };

        fakePublisher = events -> publishedEvents.addAll(events);

        createOrderService = new CreateOrderService(fakeRepository, fakePublisher);
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        CreateOrderCommand command = new CreateOrderCommand(
                "customer-001",
                List.of(
                        new CreateOrderCommand.ProductRequest("p1", "Laptop", 1500.0),
                        new CreateOrderCommand.ProductRequest("p2", "Mouse", 25.0)
                )
        );

        OrderResponse response = createOrderService.createOrder(command);

        assertNotNull(response.id());
        assertEquals("customer-001", response.customerId());
        assertEquals(1525.0, response.totalAmount());
        assertEquals(OrderStatus.CREATED, response.status());
        assertEquals(2, response.products().size());
    }

    @Test
    void shouldPublishOrderCreatedEvent() {
        CreateOrderCommand command = new CreateOrderCommand(
                "customer-001",
                List.of(new CreateOrderCommand.ProductRequest("p1", "Laptop", 999.0))
        );

        createOrderService.createOrder(command);

        assertEquals(1, publishedEvents.size());
        assertInstanceOf(OrderCreatedEvent.class, publishedEvents.get(0));

        OrderCreatedEvent event = (OrderCreatedEvent) publishedEvents.get(0);
        assertEquals("customer-001", event.getCustomerId());
        assertEquals(999.0, event.getTotalAmount());
    }

    @Test
    void shouldThrowWhenCustomerIdIsBlank() {
        CreateOrderCommand command = new CreateOrderCommand(
                "",
                List.of(new CreateOrderCommand.ProductRequest("p1", "Laptop", 1500.0))
        );

        assertThrows(IllegalArgumentException.class,
                () -> createOrderService.createOrder(command));
    }

    @Test
    void shouldThrowWhenProductListIsEmpty() {
        CreateOrderCommand command = new CreateOrderCommand(
                "customer-001",
                List.of()
        );

        assertThrows(IllegalArgumentException.class,
                () -> createOrderService.createOrder(command));
    }
}
