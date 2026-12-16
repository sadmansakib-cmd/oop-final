package com.corporate.controller;

import com.corporate.config.RequireRole;
import com.corporate.model.Role;
import com.corporate.service.InquiryService;
import com.corporate.service.PortalDtos.InquiryResponse;
import com.corporate.service.PortalDtos.InquiryStatusRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Demonstrates: Role-protected inquiry review and status transition controller. */
@RestController
@RequestMapping("/api/admin/inquiries")
@RequireRole({Role.ADMIN, Role.EDITOR})
public class AdminInquiryController {

    private final InquiryService inquiryService;

    public AdminInquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    @GetMapping
    public List<InquiryResponse> listInquiries() {
        return this.inquiryService.listAll();
    }

    @PatchMapping("/{id}/status")
    public InquiryResponse patchStatus(
            @PathVariable Long id,
            @Valid @RequestBody InquiryStatusRequest request) {
        return this.inquiryService.updateStatus(id, request.status());
    }

    @PutMapping("/{id}/status")
    public InquiryResponse putStatus(
            @PathVariable Long id,
            @Valid @RequestBody InquiryStatusRequest request) {
        return this.inquiryService.updateStatus(id, request.status());
    }
}
