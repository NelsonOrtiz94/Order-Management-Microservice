package org.example.domain.event;

/**
 * Evento que se dispara cuando una orden es cancelada.
 */
public class OrderCancelledEvent extends DomainEvent {

    private final String orderId;
    private final String customerId;

    public OrderCancelledEvent(String orderId, String customerId) {
        super();
        this.orderId = orderId;
        this.customerId = customerId;
    }

    public String getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
}

