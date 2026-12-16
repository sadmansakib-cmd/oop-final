package com.corporate.repository;

import com.corporate.model.Employee;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Demonstrates: Spring Data JPA repository interface for Employee entities. */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByDepartmentId(Long departmentId);

    Optional<Employee> findByEmployeeCodeIgnoreCase(String employeeCode);
}
