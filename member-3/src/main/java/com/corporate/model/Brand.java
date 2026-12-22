package com.corporate.model;

import com.corporate.exception.InvalidDomainDataException;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Demonstrates: Composition (Brand owns Products and belongs to BusinessDivision) and encapsulation. */
@Entity
@Table(name = "brands")
public class Brand {

    public static final String DEFAULT_ORIGIN = "Bangladesh";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(nullable = false, length = 220)
    private String tagline;

    @Column(nullable = false, length = 80)
    private String originCountry;

    // Composition back-reference to owning BusinessDivision
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "division_id")
    private BusinessDivision division;

    // Composition: Brand owns and manages its Product instances
    @OneToMany(mappedBy = "brand", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Product> products = new ArrayList<>();

    protected Brand() {
        // Required by JPA
    }

    public Brand(String name, String tagline) {
        // this() constructor chaining to full constructor
        this(name, tagline, DEFAULT_ORIGIN);
    }

    public Brand(String name, String tagline, String originCountry) {
        this.setName(name);
        this.setTagline(tagline);
        this.setOriginCountry(originCountry);
    }

    public void addProduct(Product product) {
        if (product == null) {
            throw new InvalidDomainDataException("Product cannot be null.");
        }
        if (!this.products.contains(product)) {
            this.products.add(product);
        }
        product.setBrand(this);
    }

    public void removeProduct(Product product) {
        if (product != null) {
            this.products.remove(product);
            product.setBrand(null);
        }
    }

    public List<Product> getProducts() {
        return Collections.unmodifiableList(this.products);
    }

    public Long getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        if (name == null || name.trim().length() < 2) {
            throw new InvalidDomainDataException("Brand name must be at least 2 characters.");
        }
        this.name = name.trim();
    }

    public String getTagline() {
        return this.tagline;
    }

    public void setTagline(String tagline) {
        if (tagline == null || tagline.isBlank()) {
            throw new InvalidDomainDataException("Brand tagline must not be blank.");
        }
        this.tagline = tagline.trim();
    }

    public String getOriginCountry() {
        return this.originCountry;
    }

    public void setOriginCountry(String originCountry) {
        this.originCountry = (originCountry == null || originCountry.isBlank())
                ? DEFAULT_ORIGIN
                : originCountry.trim();
    }

    public BusinessDivision getDivision() {
        return this.division;
    }

    public void setDivision(BusinessDivision division) {
        this.division = division;
    }
}
