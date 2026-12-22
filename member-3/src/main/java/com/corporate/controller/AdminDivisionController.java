package com.corporate.controller;

import com.corporate.config.RequireRole;
import com.corporate.model.Role;
import com.corporate.service.DivisionService;
import com.corporate.service.PortalDtos.DivisionRequest;
import com.corporate.service.PortalDtos.DivisionResponse;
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
import org.springframework.web.bind.annotation.RestController;

/** Demonstrates: Role-protected BusinessDivision CRUD controller with ADMIN-only deletion. */
@RestController
@RequestMapping("/api/admin/divisions")
@RequireRole({Role.ADMIN, Role.EDITOR})
public class AdminDivisionController {

    private final DivisionService divisionService;

    public AdminDivisionController(DivisionService divisionService) {
        this.divisionService = divisionService;
    }

    @GetMapping
    public List<DivisionResponse> listDivisions() {
        return this.divisionService.listAll();
    }

    @GetMapping("/{id}")
    public DivisionResponse getDivision(@PathVariable Long id) {
        return this.divisionService.getById(id);
    }

    @PostMapping
    public ResponseEntity<DivisionResponse> createDivision(@Valid @RequestBody DivisionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.divisionService.create(request));
    }

    @PutMapping("/{id}")
    public DivisionResponse updateDivision(
            @PathVariable Long id,
            @Valid @RequestBody DivisionRequest request) {
        return this.divisionService.update(id, request);
    }

    // Method-level @RequireRole overrides class-level annotation so EDITOR receives 403
    @DeleteMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public ResponseEntity<Void> deleteDivision(@PathVariable Long id) {
        this.divisionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
