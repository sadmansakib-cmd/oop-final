package com.corporate.service;

import com.corporate.exception.InvalidDomainDataException;
import com.corporate.exception.ResourceNotFoundException;
import com.corporate.model.Brand;
import com.corporate.model.BusinessDivision;
import com.corporate.repository.BrandRepository;
import com.corporate.service.PortalDtos.BrandRequest;
import com.corporate.service.PortalDtos.BrandResponse;
import com.corporate.service.PortalDtos.ProductResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Demonstrates: Service layer orchestrating Brand-Product composition and division ownership. */
@Service
public class BrandService {

    private final BrandRepository brandRepository;
    private final DivisionService divisionService;

    public BrandService(BrandRepository brandRepository, DivisionService divisionService) {
        this.brandRepository = brandRepository;
        this.divisionService = divisionService;
    }

    @Transactional(readOnly = true)
    public List<BrandResponse> listAll(Long divisionId) {
        List<Brand> brands = (divisionId != null)
                ? this.brandRepository.findByDivisionId(divisionId)
                : this.brandRepository.findAll();
        return brands.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BrandResponse getById(Long id) {
        return toResponse(findBrandOrThrow(id));
    }

    @Transactional
    public BrandResponse create(BrandRequest request) {
        if (this.brandRepository.findByNameIgnoreCase(request.name().trim()).isPresent()) {
            throw new InvalidDomainDataException("Brand name already exists: " + request.name());
        }
        BusinessDivision division = this.divisionService.findDivisionOrThrow(request.divisionId());
        Brand brand = new Brand(request.name(), request.tagline(), request.originCountry());
        division.addBrand(brand);
        return toResponse(this.brandRepository.save(brand));
    }

    @Transactional
    public BrandResponse update(Long id, BrandRequest request) {
        Brand brand = findBrandOrThrow(id);
        this.brandRepository.findByNameIgnoreCase(request.name().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new InvalidDomainDataException("Brand name already exists: " + request.name());
                });
        BusinessDivision newDivision = this.divisionService.findDivisionOrThrow(request.divisionId());
        brand.setName(request.name());
        brand.setTagline(request.tagline());
        brand.setOriginCountry(request.originCountry());
        if (brand.getDivision() == null || !brand.getDivision().getId().equals(newDivision.getId())) {
            if (brand.getDivision() != null) {
                brand.getDivision().removeBrand(brand);
            }
            newDivision.addBrand(brand);
        }
        return toResponse(this.brandRepository.save(brand));
    }

    @Transactional
    public void delete(Long id) {
        Brand brand = findBrandOrThrow(id);
        if (brand.getDivision() != null) {
            brand.getDivision().removeBrand(brand);
        }
        this.brandRepository.delete(brand);
    }

    public Brand findBrandOrThrow(Long id) {
        return this.brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found with id: " + id));
    }

    private BrandResponse toResponse(Brand brand) {
        List<ProductResponse> products = brand.getProducts().stream()
                .map(ProductService::toProductResponse)
                .toList();
        Long divisionId = brand.getDivision() != null ? brand.getDivision().getId() : null;
        String divisionName = brand.getDivision() != null ? brand.getDivision().getName() : null;
        return new BrandResponse(
                brand.getId(),
                brand.getName(),
                brand.getTagline(),
                brand.getOriginCountry(),
                divisionId,
                divisionName,
                products);
    }
}
