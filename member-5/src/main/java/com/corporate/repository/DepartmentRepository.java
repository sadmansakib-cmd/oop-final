package com.corporate.repository;

import com.corporate.model.Department;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Demonstrates: Spring Data JPA repository interface for Department aggregates. */
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByCodeIgnoreCase(String code);
}
