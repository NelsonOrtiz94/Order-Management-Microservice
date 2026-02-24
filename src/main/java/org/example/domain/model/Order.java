package org.example.domain.model;

import org.example.domain.event.DomainEvent;
import org.example.domain.event.OrderCancelledEvent;
import org.example.domain.event.OrderConfirmedEvent;
import org.example.domain.event.OrderCreatedEvent;
import org.example.domain.exception.InvalidOrderStateException;
import org.example.domain.valueobject.CustomerId;
import org.example.domain.valueobject.Money;
import org.example.domain.valueobject.OrderId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {

    private final OrderId id;
    private final CustomerId customerId;
    private final List<Product> products;
    private Money totalAmount;
    private OrderStatus status;

    // Lista interna de eventos pendientes de publicar
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    public Order(CustomerId customerId, List<Product> products) {
        if (customerId == null) {
            throw new IllegalArgumentException("El customerId no puede ser nulo");
        }
        if (products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Una orden debe tener al menos un producto");
        }
        this.id = OrderId.generate();
        this.customerId = customerId;
        this.products = List.copyOf(products);
        this.status = OrderStatus.CREATED;
        this.totalAmount = calculateTotal();

        // Registrar evento de creación
        domainEvents.add(new OrderCreatedEvent(
                this.id.getValue(),
                this.customerId.getValue(),
                this.totalAmount.getValue()
        ));
    }

    // Constructor para reconstrucción desde persistencia (sin eventos)
    public Order(OrderId id, CustomerId customerId, List<Product> products, OrderStatus status, Money totalAmount) {
        this.id = id;
        this.customerId = customerId;
        this.products = List.copyOf(products);
        this.status = status;
        this.totalAmount = totalAmount;
    }

    private Money calculateTotal() {
        return products.stream()
                .map(Product::getPrice)
                .reduce(Money.zero(), Money::add);
    }

    public void confirm() {
        if (status != OrderStatus.CREATED) {
            throw new InvalidOrderStateException(
                    "Solo se pueden confirmar órdenes en estado CREATED. Estado actual: " + status);
        }
        this.status = OrderStatus.CONFIRMED;

        // Registrar evento de confirmación
        domainEvents.add(new OrderConfirmedEvent(
                this.id.getValue(),
                this.customerId.getValue()
        ));
    }

    public void cancel() {
        if (status != OrderStatus.CREATED) {
            throw new InvalidOrderStateException(
                    "Solo se pueden cancelar órdenes en estado CREATED. Estado actual: " + status);
        }
        this.status = OrderStatus.CANCELLED;

        // Registrar evento de cancelación
        domainEvents.add(new OrderCancelledEvent(
                this.id.getValue(),
                this.customerId.getValue()
        ));
    }

    /**
     * Devuelve los eventos pendientes y los borra de la lista interna.
     * El servicio de aplicación los recoge y los publica DESPUÉS de guardar.
     */
    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> pending = List.copyOf(domainEvents);
        domainEvents.clear();
        return pending;
    }

    public OrderId getId() { return id; }
    public CustomerId getCustomerId() { return customerId; }
    public List<Product> getProducts() { return Collections.unmodifiableList(products); }
    public Money getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
}
