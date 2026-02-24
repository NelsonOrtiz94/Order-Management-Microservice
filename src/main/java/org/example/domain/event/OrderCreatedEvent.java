package org.example.domain.event;

/**
 * Evento que se dispara cuando una orden es creada exitosamente.
 */
public class OrderCreatedEvent extends DomainEvent {

    private final String orderId;
    private final String customerId;
    private final double totalAmount;

    public OrderCreatedEvent(String orderId, String customerId, double totalAmount) {
        super();
        this.orderId = orderId;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
    }

    public String getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
    public double getTotalAmount() { return totalAmount; }
}

