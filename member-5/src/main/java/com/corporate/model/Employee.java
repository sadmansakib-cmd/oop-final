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

/** Demonstrates: Composition part entity (Employee owned by Department) with encapsulated validation. */
@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String employeeCode;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 100)
    private String jobTitle;

    @Column(nullable = false, length = 160)
    private String email;

    // Composition back-reference to owning Department
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    protected Employee() {
        // Required by JPA
    }

    public Employee(String employeeCode, String fullName, String jobTitle, String email) {
        this.setEmployeeCode(employeeCode);
        this.setFullName(fullName);
        this.setJobTitle(jobTitle);
        this.setEmail(email);
    }

    public Long getId() {
        return this.id;
    }

    public String getEmployeeCode() {
        return this.employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        if (employeeCode == null || employeeCode.trim().length() < 2) {
            throw new InvalidDomainDataException("Employee code must be at least 2 characters.");
        }
        this.employeeCode = employeeCode.trim().toUpperCase();
    }

    public String getFullName() {
        return this.fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().length() < 2) {
            throw new InvalidDomainDataException("Employee fullName must be at least 2 characters.");
        }
        this.fullName = fullName.trim();
    }

    public String getJobTitle() {
        return this.jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        if (jobTitle == null || jobTitle.isBlank()) {
            throw new InvalidDomainDataException("Employee jobTitle must not be blank.");
        }
        this.jobTitle = jobTitle.trim();
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new InvalidDomainDataException("Employee email must be valid.");
        }
        this.email = email.trim().toLowerCase();
    }

    public Department getDepartment() {
        return this.department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }
}
