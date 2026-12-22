package com.corporate.repository;

import com.corporate.model.Brand;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Demonstrates: Spring Data JPA repository interface for Brand entities. */
public interface BrandRepository extends JpaRepository<Brand, Long> {

    List<Brand> findByDivisionId(Long divisionId);

    Optional<Brand> findByNameIgnoreCase(String name);
}
