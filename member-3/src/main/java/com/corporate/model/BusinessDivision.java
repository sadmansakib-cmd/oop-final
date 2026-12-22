package com.corporate.model;

import com.corporate.exception.InvalidDomainDataException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Demonstrates: Composition (BusinessDivision owns Brands) and encapsulation. */
@Entity
@Table(name = "business_divisions")
public class BusinessDivision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 600)
    private String sectorSummary;

    @Column(nullable = false, length = 100)
    private String headName;

    // Composition: BusinessDivision owns and manages its Brand instances
    @OneToMany(mappedBy = "division", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Brand> brands = new ArrayList<>();

    protected BusinessDivision() {
        // Required by JPA
    }

    public BusinessDivision(String code, String name, String sectorSummary, String headName) {
        this.setCode(code);
        this.setName(name);
        this.setSectorSummary(sectorSummary);
        this.setHeadName(headName);
    }

    public void addBrand(Brand brand) {
        if (brand == null) {
            throw new InvalidDomainDataException("Brand cannot be null.");
        }
        if (!this.brands.contains(brand)) {
            this.brands.add(brand);
        }
        brand.setDivision(this);
    }

    public void removeBrand(Brand brand) {
        if (brand != null) {
            this.brands.remove(brand);
            brand.setDivision(null);
        }
    }

    public List<Brand> getBrands() {
        return Collections.unmodifiableList(this.brands);
    }

    public Long getId() {
        return this.id;
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        if (code == null || code.trim().length() < 2) {
            throw new InvalidDomainDataException("Division code must be at least 2 characters.");
        }
        this.code = code.trim().toUpperCase();
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        if (name == null || name.trim().length() < 2) {
            throw new InvalidDomainDataException("Division name must be at least 2 characters.");
        }
        this.name = name.trim();
    }

    public String getSectorSummary() {
        return this.sectorSummary;
    }

    public void setSectorSummary(String sectorSummary) {
        if (sectorSummary == null || sectorSummary.isBlank()) {
            throw new InvalidDomainDataException("Sector summary must not be blank.");
        }
        this.sectorSummary = sectorSummary.trim();
    }

    public String getHeadName() {
        return this.headName;
    }

    public void setHeadName(String headName) {
        if (headName == null || headName.isBlank()) {
            throw new InvalidDomainDataException("Division head name must not be blank.");
        }
        this.headName = headName.trim();
    }
}
