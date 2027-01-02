package com.vivek.lab.cache;

import java.io.Serializable;

/**
 * Domain model representing a product.
 * Implements Serializable so Redis can cleanly serialize/deserialize objects if default JDK serialization is used,
 * though JSON (GenericJackson2JsonRedisSerializer) is preferred in production.
 */
public class Product implements Serializable {

    private String id;
    private String name;
    private double price;

    // Default constructor required for Jackson JSON deserialization
    public Product() {}

    public Product(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
