package com.corporate.service;

import com.corporate.exception.InvalidDomainDataException;
import com.corporate.exception.ResourceNotFoundException;
import com.corporate.model.Brand;
import com.corporate.model.BusinessDivision;
import com.corporate.repository.BusinessDivisionRepository;
import com.corporate.service.PortalDtos.BrandSummaryDto;
import com.corporate.service.PortalDtos.DivisionRequest;
import com.corporate.service.PortalDtos.DivisionResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Demonstrates: Service layer managing BusinessDivision-Brand composition. */
@Service
public class DivisionService {

    private final BusinessDivisionRepository divisionRepository;

    public DivisionService(BusinessDivisionRepository divisionRepository) {
        this.divisionRepository = divisionRepository;
    }

    @Transactional(readOnly = true)
    public List<DivisionResponse> listAll() {
        return this.divisionRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DivisionResponse getById(Long id) {
        BusinessDivision division = findDivisionOrThrow(id);
        return toResponse(division);
    }

    @Transactional
    public DivisionResponse create(DivisionRequest request) {
        if (this.divisionRepository.findByCodeIgnoreCase(request.code().trim()).isPresent()) {
            throw new InvalidDomainDataException("Division code already exists: " + request.code());
        }
        BusinessDivision division = new BusinessDivision(
                request.code(), request.name(), request.sectorSummary(), request.headName());
        return toResponse(this.divisionRepository.save(division));
    }

    @Transactional
    public DivisionResponse update(Long id, DivisionRequest request) {
        BusinessDivision division = findDivisionOrThrow(id);
        this.divisionRepository.findByCodeIgnoreCase(request.code().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new InvalidDomainDataException("Division code already exists: " + request.code());
                });
        division.setCode(request.code());
        division.setName(request.name());
        division.setSectorSummary(request.sectorSummary());
        division.setHeadName(request.headName());
        return toResponse(this.divisionRepository.save(division));
    }

    @Transactional
    public void delete(Long id) {
        BusinessDivision division = findDivisionOrThrow(id);
        this.divisionRepository.delete(division);
    }

    public BusinessDivision findDivisionOrThrow(Long id) {
        return this.divisionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BusinessDivision not found with id: " + id));
    }

    private DivisionResponse toResponse(BusinessDivision division) {
        List<BrandSummaryDto> brandSummaries = division.getBrands().stream()
                .map(this::toBrandSummary)
                .toList();
        return new DivisionResponse(
                division.getId(),
                division.getCode(),
                division.getName(),
                division.getSectorSummary(),
                division.getHeadName(),
                brandSummaries);
    }

    private BrandSummaryDto toBrandSummary(Brand brand) {
        return new BrandSummaryDto(
                brand.getId(),
                brand.getName(),
                brand.getTagline(),
                brand.getOriginCountry(),
                brand.getProducts().size());
    }
}
