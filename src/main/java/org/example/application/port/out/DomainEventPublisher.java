package org.example.application.port.out;

import org.example.domain.event.DomainEvent;

import java.util.List;

/**
 * Puerto de salida para publicar eventos de dominio.
 * La aplicación lo usa; la infraestructura lo implementa.
 */
public interface DomainEventPublisher {
    void publish(List<DomainEvent> events);
}

