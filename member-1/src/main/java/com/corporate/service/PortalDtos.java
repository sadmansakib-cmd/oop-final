package com.corporate.service;

import com.corporate.model.InquiryStatus;
import com.corporate.model.Role;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Demonstrates: Encapsulated immutable DTO records with Bean Validation constraints. */
public final class PortalDtos {

    private PortalDtos() {
        // Namespace holder for DTO records
    }

    /** Demonstrates: Request DTO record with validation annotations for user login. */
    public record LoginRequest(
            @NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email,
            @NotBlank(message = "Password is required") String password
    ) {}

    /** Demonstrates: Request DTO record for registering a demo customer account. */
    public record RegisterCustomerRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 80) String password,
            String organizationName
    ) {}

    /** Demonstrates: Response DTO record representing authenticated user session details. */
    public record LoginResponse(
            String token,
            Long userId,
            String fullName,
            String email,
            Role role,
            String displayBadge,
            String accessSummary,
            String platformOrigin
    ) {}

    /** Demonstrates: Request DTO record for creating or updating a BusinessDivision. */
    public record DivisionRequest(
            @NotBlank @Size(min = 2, max = 30) String code,
            @NotBlank @Size(min = 2, max = 120) String name,
            @NotBlank @Size(min = 5, max = 600) String sectorSummary,
            @NotBlank @Size(min = 2, max = 100) String headName
    ) {}

    /** Demonstrates: Summary DTO record for Brand inside BusinessDivision composition. */
    public record BrandSummaryDto(
            Long id,
            String name,
            String tagline,
            String originCountry,
            int productCount
    ) {}

    /** Demonstrates: Response DTO record for BusinessDivision with composed Brands. */
    public record DivisionResponse(
            Long id,
            String code,
            String name,
            String sectorSummary,
            String headName,
            List<BrandSummaryDto> brands
    ) {}

    /** Demonstrates: Request DTO record for creating or updating a Brand. */
    public record BrandRequest(
            @NotBlank @Size(min = 2, max = 120) String name,
            @NotBlank @Size(min = 2, max = 220) String tagline,
            String originCountry,
            @NotNull(message = "divisionId is required") Long divisionId
    ) {}

    /** Demonstrates: Response DTO record for Brand with composed Products. */
    public record BrandResponse(
            Long id,
            String name,
            String tagline,
            String originCountry,
            Long divisionId,
            String divisionName,
            List<ProductResponse> products
    ) {}

    /** Demonstrates: Request DTO record for creating or updating a Product. */
    public record ProductRequest(
            @NotBlank @Size(min = 3, max = 40) String sku,
            @NotBlank @Size(min = 2, max = 150) String name,
            @NotNull @DecimalMin(value = "0.0", inclusive = true, message = "Price must be >= 0") BigDecimal price,
            @Min(value = 0, message = "stockQuantity must be >= 0") int stockQuantity,
            @NotBlank @Size(max = 40) String unit,
            @NotBlank @Size(max = 600) String description,
            @NotNull(message = "brandId is required") Long brandId,
            Boolean active
    ) {}

    /** Demonstrates: Response DTO record for Product catalog items. */
    public record ProductResponse(
            Long id,
            String sku,
            String name,
            BigDecimal price,
            int stockQuantity,
            String unit,
            String description,
            boolean active,
            Long brandId,
            String brandName
    ) {}

    /** Demonstrates: Request DTO record for creating News articles. */
    public record NewsRequest(
            @NotBlank @Size(min = 3, max = 180) String title,
            @NotBlank @Size(min = 2, max = 60) String category,
            @NotBlank @Size(min = 10, max = 2000) String content,
            Boolean publishImmediately
    ) {}

    /** Demonstrates: Response DTO record for News articles. */
    public record NewsResponse(
            Long id,
            String title,
            String category,
            String content,
            String authorName,
            boolean published,
            Instant publishedAt,
            Instant createdAt,
            String formattedLine
    ) {}

    /** Demonstrates: Request DTO record for creating corporate Events. */
    public record EventRequest(
            @NotBlank @Size(min = 3, max = 180) String title,
            @NotBlank @Size(min = 2, max = 140) String location,
            @NotBlank @Size(min = 5, max = 1500) String description,
            @NotNull(message = "eventDate is required") LocalDate eventDate,
            Boolean publishImmediately
    ) {}

    /** Demonstrates: Response DTO record for corporate Events. */
    public record EventResponse(
            Long id,
            String title,
            String location,
            String description,
            LocalDate eventDate,
            boolean published,
            Instant publishedAt,
            String formattedLine
    ) {}

    /** Demonstrates: Polymorphic publication DTO record mapped from Publishable interface. */
    public record PublicationDto(
            Long id,
            String publicationType,
            String headline,
            String summary,
            boolean published,
            String formattedLine
    ) {}

    /** Demonstrates: Request DTO record for adding an Employee to a Department. */
    public record EmployeeRequest(
            @NotBlank @Size(min = 2, max = 30) String employeeCode,
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Size(min = 2, max = 100) String jobTitle,
            @NotBlank @Email String email
    ) {}

    /** Demonstrates: Response DTO record for Employee entities. */
    public record EmployeeResponse(
            Long id,
            String employeeCode,
            String fullName,
            String jobTitle,
            String email
    ) {}

    /** Demonstrates: Response DTO record for Department with composed Employees. */
    public record DepartmentResponse(
            Long id,
            String code,
            String name,
            String location,
            List<EmployeeResponse> employees
    ) {}

    /** Demonstrates: Request DTO record for submitting a public Inquiry. */
    public record InquiryRequest(
            @NotBlank @Size(min = 2, max = 120) String senderName,
            @NotBlank @Email String senderEmail,
            String organization,
            @NotBlank @Size(min = 3, max = 160) String subject,
            @NotBlank @Size(min = 5, max = 1500) String message
    ) {}

    /** Demonstrates: Request DTO record for updating Inquiry workflow status. */
    public record InquiryStatusRequest(
            @NotNull(message = "status is required") InquiryStatus status
    ) {}

    /** Demonstrates: Response DTO record for submitted Inquiries. */
    public record InquiryResponse(
            Long id,
            String senderName,
            String senderEmail,
            String organization,
            String subject,
            String message,
            InquiryStatus status,
            Instant createdAt
    ) {}
}
