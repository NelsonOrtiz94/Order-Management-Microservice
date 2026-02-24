package org.example.domain.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Clase base de todos los eventos de dominio.
 * Un evento representa algo que YA ocurrió en el dominio.
 * Es inmutable, sin lógica, solo datos.
 */
public abstract class DomainEvent {

    private final String eventId;
    private final LocalDateTime occurredOn;

    protected DomainEvent() {
        this.eventId = UUID.randomUUID().toString();
        this.occurredOn = LocalDateTime.now();
    }

    public String getEventId() {
        return eventId;
    }

    public LocalDateTime getOccurredOn() {
        return occurredOn;
    }
}

