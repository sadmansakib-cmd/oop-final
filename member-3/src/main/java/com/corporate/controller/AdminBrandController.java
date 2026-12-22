package com.corporate.controller;

import com.corporate.config.RequireRole;
import com.corporate.model.Role;
import com.corporate.service.BrandService;
import com.corporate.service.PortalDtos.BrandRequest;
import com.corporate.service.PortalDtos.BrandResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Demonstrates: Role-protected Brand CRUD controller with ADMIN-only deletion. */
@RestController
@RequestMapping("/api/admin/brands")
@RequireRole({Role.ADMIN, Role.EDITOR})
public class AdminBrandController {

    private final BrandService brandService;

    public AdminBrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping
    public List<BrandResponse> listBrands(@RequestParam(required = false) Long divisionId) {
        return this.brandService.listAll(divisionId);
    }

    @GetMapping("/{id}")
    public BrandResponse getBrand(@PathVariable Long id) {
        return this.brandService.getById(id);
    }

    @PostMapping
    public ResponseEntity<BrandResponse> createBrand(@Valid @RequestBody BrandRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.brandService.create(request));
    }

    @PutMapping("/{id}")
    public BrandResponse updateBrand(@PathVariable Long id, @Valid @RequestBody BrandRequest request) {
        return this.brandService.update(id, request);
    }

    // Method-level @RequireRole overrides class-level annotation so EDITOR receives 403
    @DeleteMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public ResponseEntity<Void> deleteBrand(@PathVariable Long id) {
        this.brandService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
