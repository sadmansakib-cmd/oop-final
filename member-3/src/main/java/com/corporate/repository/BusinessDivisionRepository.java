package com.corporate.repository;

import com.corporate.model.BusinessDivision;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Demonstrates: Spring Data JPA repository interface for BusinessDivision aggregates. */
public interface BusinessDivisionRepository extends JpaRepository<BusinessDivision, Long> {

    Optional<BusinessDivision> findByCodeIgnoreCase(String code);
}
