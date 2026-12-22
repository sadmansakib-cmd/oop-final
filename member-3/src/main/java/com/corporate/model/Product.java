package com.corporate.model;

import com.corporate.exception.InvalidDomainDataException;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Demonstrates: Strict encapsulation with validated setters, static final invariants, and this keyword. */
@Entity
@Table(name = "products")
public class Product {

    public static final BigDecimal MIN_PRICE = BigDecimal.ZERO;
    public static final int MIN_STOCK = 0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int stockQuantity;

    @Column(nullable = false, length = 40)
    private String unit;

    @Column(nullable = false, length = 600)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    // Composition back-reference to owning Brand
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id")
    private Brand brand;

    protected Product() {
        // Required by JPA
    }

    public Product(String sku, String name, BigDecimal price, int stockQuantity, String unit, String description) {
        this.setSku(sku);
        this.setName(name);
        this.setPrice(price);
        this.setStockQuantity(stockQuantity);
        this.setUnit(unit);
        this.setDescription(description);
        this.active = true;
    }

    public void adjustStock(int delta) {
        this.setStockQuantity(this.stockQuantity + delta);
    }

    public Long getId() {
        return this.id;
    }

    public String getSku() {
        return this.sku;
    }

    public void setSku(String sku) {
        if (sku == null || sku.trim().length() < 3 || sku.trim().length() > 40) {
            throw new InvalidDomainDataException("Product SKU must be between 3 and 40 characters.");
        }
        this.sku = sku.trim().toUpperCase();
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        if (name == null || name.trim().length() < 2 || name.trim().length() > 150) {
            throw new InvalidDomainDataException("Product name must be between 2 and 150 characters.");
        }
        this.name = name.trim();
    }

    public BigDecimal getPrice() {
        return this.price;
    }

    public void setPrice(BigDecimal price) {
        if (price == null || price.compareTo(MIN_PRICE) < 0) {
            throw new InvalidDomainDataException("Product price must be non-null and >= 0.");
        }
        this.price = price;
    }

    public int getStockQuantity() {
        return this.stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < MIN_STOCK) {
            throw new InvalidDomainDataException("Product stockQuantity cannot be negative.");
        }
        this.stockQuantity = stockQuantity;
    }

    public String getUnit() {
        return this.unit;
    }

    public void setUnit(String unit) {
        if (unit == null || unit.isBlank() || unit.trim().length() > 40) {
            throw new InvalidDomainDataException("Product unit must be 1 to 40 characters.");
        }
        this.unit = unit.trim();
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new InvalidDomainDataException("Product description must not be blank.");
        }
        this.description = description.trim();
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Brand getBrand() {
        return this.brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }
}
