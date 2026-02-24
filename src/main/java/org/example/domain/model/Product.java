package org.example.domain.model;

import org.example.domain.valueobject.Money;

public class Product {

    private final String id;
    private final String name;
    private final Money price;

    public Product(String id, String name, Money price) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("El id del producto no puede ser vacío");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("El nombre del producto no puede ser vacío");
        if (price == null) throw new IllegalArgumentException("El precio no puede ser nulo");
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Money getPrice() { return price; }
}
