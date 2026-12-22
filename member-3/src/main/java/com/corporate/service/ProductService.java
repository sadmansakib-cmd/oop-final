package com.corporate.service;

import com.corporate.exception.InvalidDomainDataException;
import com.corporate.exception.ResourceNotFoundException;
import com.corporate.model.Brand;
import com.corporate.model.Product;
import com.corporate.repository.ProductRepository;
import com.corporate.service.PortalDtos.ProductRequest;
import com.corporate.service.PortalDtos.ProductResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Demonstrates: Service layer enforcing Product setter encapsulation and Brand composition. */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final BrandService brandService;

    public ProductService(ProductRepository productRepository, BrandService brandService) {
        this.productRepository = productRepository;
        this.brandService = brandService;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listAll(Long brandId, String search) {
        String term = (search == null) ? "" : search.trim().toLowerCase();
        List<Product> products;
        if (brandId != null) {
            products = this.productRepository.findByBrandId(brandId);
            if (!term.isEmpty()) {
                products = products.stream()
                        .filter(p -> matchesSearchTerm(p, term))
                        .toList();
            }
        } else if (!term.isEmpty()) {
            products = this.productRepository.findAll().stream()
                    .filter(p -> matchesSearchTerm(p, term))
                    .toList();
        } else {
            products = this.productRepository.findAll();
        }
        return products.stream().map(ProductService::toProductResponse).toList();
    }

    private boolean matchesSearchTerm(Product product, String lowerTerm) {
        return product.getName().toLowerCase().contains(lowerTerm)
                || product.getDescription().toLowerCase().contains(lowerTerm)
                || product.getSku().toLowerCase().contains(lowerTerm);
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return toProductResponse(findProductOrThrow(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (this.productRepository.findBySkuIgnoreCase(request.sku().trim()).isPresent()) {
            throw new InvalidDomainDataException("Product SKU already exists: " + request.sku());
        }
        Brand brand = this.brandService.findBrandOrThrow(request.brandId());
        Product product = new Product(
                request.sku(),
                request.name(),
                request.price(),
                request.stockQuantity(),
                request.unit(),
                request.description());
        if (request.active() != null) {
            product.setActive(request.active());
        }
        brand.addProduct(product);
        return toProductResponse(this.productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findProductOrThrow(id);
        this.productRepository.findBySkuIgnoreCase(request.sku().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new InvalidDomainDataException("Product SKU already exists: " + request.sku());
                });

        product.setSku(request.sku());
        product.setName(request.name());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setUnit(request.unit());
        product.setDescription(request.description());
        if (request.active() != null) {
            product.setActive(request.active());
        }

        Brand targetBrand = this.brandService.findBrandOrThrow(request.brandId());
        if (product.getBrand() == null || !product.getBrand().getId().equals(targetBrand.getId())) {
            if (product.getBrand() != null) {
                product.getBrand().removeProduct(product);
            }
            targetBrand.addProduct(product);
        }
        return toProductResponse(this.productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = findProductOrThrow(id);
        if (product.getBrand() != null) {
            product.getBrand().removeProduct(product);
        }
        this.productRepository.delete(product);
    }

    public Product findProductOrThrow(Long id) {
        return this.productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    public static ProductResponse toProductResponse(Product product) {
        Long brandId = product.getBrand() != null ? product.getBrand().getId() : null;
        String brandName = product.getBrand() != null ? product.getBrand().getName() : null;
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getUnit(),
                product.getDescription(),
                product.isActive(),
                brandId,
                brandName);
    }
}
