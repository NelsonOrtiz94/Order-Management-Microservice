package org.example.domain.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String orderId) {
        super("Orden no encontrada con id: " + orderId);
    }
}

