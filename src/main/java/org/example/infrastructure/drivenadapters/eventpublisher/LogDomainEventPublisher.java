package org.example.infrastructure.drivenadapters.eventpublisher;

import org.example.application.port.out.DomainEventPublisher;
import org.example.domain.event.DomainEvent;
import org.example.domain.event.OrderCancelledEvent;
import org.example.domain.event.OrderConfirmedEvent;
import org.example.domain.event.OrderCreatedEvent;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.logging.Logger;

/**
 * Adaptador de salida simulado para publicación de eventos de dominio.
 * En producción real, aquí se publicaría a Kafka, RabbitMQ, etc.
 * Por ahora, imprime en consola con Logger (sin System.out.println).
 */
@Component
public class LogDomainEventPublisher implements DomainEventPublisher {

    private static final Logger log = Logger.getLogger(LogDomainEventPublisher.class.getName());

    @Override
    public void publish(List<DomainEvent> events) {
        events.forEach(this::handle);
    }

    private void handle(DomainEvent event) {
        if (event instanceof OrderCreatedEvent e) {
            log.info(String.format(
                "[EVENT] OrderCreatedEvent | orderId=%s | customerId=%s | total=%.2f | at=%s",
                e.getOrderId(), e.getCustomerId(), e.getTotalAmount(), e.getOccurredOn()
            ));
        } else if (event instanceof OrderConfirmedEvent e) {
            log.info(String.format(
                "[EVENT] OrderConfirmedEvent | orderId=%s | customerId=%s | at=%s",
                e.getOrderId(), e.getCustomerId(), e.getOccurredOn()
            ));
        } else if (event instanceof OrderCancelledEvent e) {
            log.info(String.format(
                "[EVENT] OrderCancelledEvent | orderId=%s | customerId=%s | at=%s",
                e.getOrderId(), e.getCustomerId(), e.getOccurredOn()
            ));
        } else {
            log.info("[EVENT] Unknown event: " + event.getClass().getSimpleName());
        }
    }
}

