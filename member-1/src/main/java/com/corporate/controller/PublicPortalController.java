package com.corporate.controller;

import com.corporate.service.BrandService;
import com.corporate.service.DepartmentService;
import com.corporate.service.DivisionService;
import com.corporate.service.EventService;
import com.corporate.service.InquiryService;
import com.corporate.service.NewsService;
import com.corporate.service.PortalDtos.BrandResponse;
import com.corporate.service.PortalDtos.DepartmentResponse;
import com.corporate.service.PortalDtos.DivisionResponse;
import com.corporate.service.PortalDtos.EventResponse;
import com.corporate.service.PortalDtos.InquiryRequest;
import com.corporate.service.PortalDtos.InquiryResponse;
import com.corporate.service.PortalDtos.NewsResponse;
import com.corporate.service.PortalDtos.ProductResponse;
import com.corporate.service.PortalDtos.PublicationDto;
import com.corporate.service.ProductService;
import com.corporate.service.PublicationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Demonstrates: Public corporate REST endpoints and overloaded news search delegation. */
@RestController
@RequestMapping("/api")
public class PublicPortalController {

    private final DivisionService divisionService;
    private final BrandService brandService;
    private final ProductService productService;
    private final NewsService newsService;
    private final EventService eventService;
    private final PublicationService publicationService;
    private final DepartmentService departmentService;
    private final InquiryService inquiryService;

    public PublicPortalController(
            DivisionService divisionService,
            BrandService brandService,
            ProductService productService,
            NewsService newsService,
            EventService eventService,
            PublicationService publicationService,
            DepartmentService departmentService,
            InquiryService inquiryService) {
        this.divisionService = divisionService;
        this.brandService = brandService;
        this.productService = productService;
        this.newsService = newsService;
        this.eventService = eventService;
        this.publicationService = publicationService;
        this.departmentService = departmentService;
        this.inquiryService = inquiryService;
    }

    @GetMapping("/divisions")
    public List<DivisionResponse> listDivisions() {
        return this.divisionService.listAll();
    }

    @GetMapping("/divisions/{id}")
    public DivisionResponse getDivision(@PathVariable Long id) {
        return this.divisionService.getById(id);
    }

    @GetMapping("/brands")
    public List<BrandResponse> listBrands(@RequestParam(required = false) Long divisionId) {
        return this.brandService.listAll(divisionId);
    }

    @GetMapping("/brands/{id}")
    public BrandResponse getBrand(@PathVariable Long id) {
        return this.brandService.getById(id);
    }

    @GetMapping("/products")
    public List<ProductResponse> listProducts(
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String search) {
        return this.productService.listAll(brandId, search);
    }

    @GetMapping("/products/{id}")
    public ProductResponse getProduct(@PathVariable Long id) {
        return this.productService.getById(id);
    }

    @GetMapping("/news")
    public List<NewsResponse> listPublishedNews() {
        return this.newsService.listNews(false);
    }

    @GetMapping("/news/{id}")
    public NewsResponse getPublishedNews(@PathVariable Long id) {
        return this.newsService.getById(id, false);
    }

    @GetMapping("/news/search")
    public List<NewsResponse> searchPublishedNews(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        if (category == null || category.isBlank()) {
            return this.newsService.searchNews(keyword);
        }
        return this.newsService.searchNews(keyword, category);
    }

    @GetMapping("/events")
    public List<EventResponse> listPublishedEvents() {
        return this.eventService.listEvents(false);
    }

    @GetMapping("/events/{id}")
    public EventResponse getPublishedEvent(@PathVariable Long id) {
        return this.eventService.getById(id, false);
    }

    @GetMapping("/publications")
    public List<PublicationDto> listPublications() {
        return this.publicationService.listPublishedStream();
    }

    @GetMapping("/departments")
    public List<DepartmentResponse> listDepartments() {
        return this.departmentService.listAll();
    }

    @GetMapping("/departments/{id}")
    public DepartmentResponse getDepartment(@PathVariable Long id) {
        return this.departmentService.getById(id);
    }

    @PostMapping("/inquiries")
    public ResponseEntity<InquiryResponse> submitInquiry(@Valid @RequestBody InquiryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.inquiryService.submit(request));
    }
}
