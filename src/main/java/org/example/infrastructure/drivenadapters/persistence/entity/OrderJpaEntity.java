package org.example.infrastructure.drivenadapters.persistence.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA — vive SOLO en infraestructura.
 * No contamina el dominio con anotaciones de persistencia.
 */
@Entity
@Table(name = "orders")
public class OrderJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "total_amount", nullable = false)
    private double totalAmount;

    @Column(name = "status", nullable = false)
    private String status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private List<ProductJpaEntity> products = new ArrayList<>();

    protected OrderJpaEntity() {}

    public OrderJpaEntity(String id, String customerId, double totalAmount, String status,
                          List<ProductJpaEntity> products) {
        this.id = id;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.products = products;
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public List<ProductJpaEntity> getProducts() { return products; }
}

