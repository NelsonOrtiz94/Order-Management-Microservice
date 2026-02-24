package org.example.infrastructure.drivenadapters.persistence.mapper;

import org.example.domain.model.Order;
import org.example.domain.model.OrderStatus;
import org.example.domain.model.Product;
import org.example.domain.valueobject.CustomerId;
import org.example.domain.valueobject.Money;
import org.example.domain.valueobject.OrderId;
import org.example.infrastructure.drivenadapters.persistence.entity.OrderJpaEntity;
import org.example.infrastructure.drivenadapters.persistence.entity.ProductJpaEntity;

import java.util.List;

/**
 * Mapper de persistencia: convierte entre entidades JPA y entidades de dominio.
 * Vive en infraestructura — el dominio no sabe que existe.
 */
public class OrderPersistenceMapper {

    private OrderPersistenceMapper() {}

    public static OrderJpaEntity toJpaEntity(Order order) {
        List<ProductJpaEntity> products = order.getProducts().stream()
                .map(p -> new ProductJpaEntity(p.getId(), p.getName(), p.getPrice().getValue()))
                .toList();

        return new OrderJpaEntity(
                order.getId().getValue(),
                order.getCustomerId().getValue(),
                order.getTotalAmount().getValue(),
                order.getStatus().name(),
                products
        );
    }

    public static Order toDomain(OrderJpaEntity entity) {
        List<Product> products = entity.getProducts().stream()
                .map(p -> new Product(p.getId(), p.getName(), Money.of(p.getPrice())))
                .toList();

        return new Order(
                OrderId.of(entity.getId()),
                CustomerId.of(entity.getCustomerId()),
                products,
                OrderStatus.valueOf(entity.getStatus()),
                Money.of(entity.getTotalAmount())
        );
    }
}

