package org.example.infrastructure.drivenadapters.persistence.repository;

import org.example.infrastructure.drivenadapters.persistence.entity.OrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository — solo conoce la entidad JPA, nunca el dominio.
 */
public interface SpringOrderRepository extends JpaRepository<OrderJpaEntity, String> {
}

