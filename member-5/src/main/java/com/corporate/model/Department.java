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

/** Demonstrates: Composition (Department owns Employees) and encapsulation. */
@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 100)
    private String location;

    // Composition: Department owns and manages its Employee records
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Employee> employees = new ArrayList<>();

    protected Department() {
        // Required by JPA
    }

    public Department(String code, String name, String location) {
        this.setCode(code);
        this.setName(name);
        this.setLocation(location);
    }

    public void addEmployee(Employee employee) {
        if (employee == null) {
            throw new InvalidDomainDataException("Employee cannot be null.");
        }
        if (!this.employees.contains(employee)) {
            this.employees.add(employee);
        }
        employee.setDepartment(this);
    }

    public void removeEmployee(Employee employee) {
        if (employee != null) {
            this.employees.remove(employee);
            employee.setDepartment(null);
        }
    }

    public List<Employee> getEmployees() {
        return Collections.unmodifiableList(this.employees);
    }

    public Long getId() {
        return this.id;
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        if (code == null || code.trim().length() < 2) {
            throw new InvalidDomainDataException("Department code must be at least 2 characters.");
        }
        this.code = code.trim().toUpperCase();
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        if (name == null || name.trim().length() < 2) {
            throw new InvalidDomainDataException("Department name must be at least 2 characters.");
        }
        this.name = name.trim();
    }

    public String getLocation() {
        return this.location;
    }

    public void setLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new InvalidDomainDataException("Department location must not be blank.");
        }
        this.location = location.trim();
    }
}
