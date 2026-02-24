package org.example.domain.event;

/**
 * Evento que se dispara cuando una orden es confirmada.
 */
public class OrderConfirmedEvent extends DomainEvent {

    private final String orderId;
    private final String customerId;

    public OrderConfirmedEvent(String orderId, String customerId) {
        super();
        this.orderId = orderId;
        this.customerId = customerId;
    }

    public String getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
}

