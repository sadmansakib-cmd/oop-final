package com.corporate.service;

import com.corporate.exception.ResourceNotFoundException;
import com.corporate.model.Inquiry;
import com.corporate.model.InquiryStatus;
import com.corporate.repository.InquiryRepository;
import com.corporate.service.PortalDtos.InquiryRequest;
import com.corporate.service.PortalDtos.InquiryResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Demonstrates: Service layer handling customer Inquiry validation and lifecycle updates. */
@Service
public class InquiryService {

    private final InquiryRepository inquiryRepository;

    public InquiryService(InquiryRepository inquiryRepository) {
        this.inquiryRepository = inquiryRepository;
    }

    @Transactional
    public InquiryResponse submit(InquiryRequest request) {
        Inquiry inquiry = new Inquiry(
                request.senderName(),
                request.senderEmail(),
                request.organization(),
                request.subject(),
                request.message());
        return toResponse(this.inquiryRepository.save(inquiry));
    }

    @Transactional(readOnly = true)
    public List<InquiryResponse> listAll() {
        return this.inquiryRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public InquiryResponse updateStatus(Long id, InquiryStatus status) {
        Inquiry inquiry = this.inquiryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inquiry not found with id: " + id));
        inquiry.setStatus(status);
        return toResponse(this.inquiryRepository.save(inquiry));
    }

    private InquiryResponse toResponse(Inquiry inquiry) {
        return new InquiryResponse(
                inquiry.getId(),
                inquiry.getSenderName(),
                inquiry.getSenderEmail(),
                inquiry.getOrganization(),
                inquiry.getSubject(),
                inquiry.getMessage(),
                inquiry.getStatus(),
                inquiry.getCreatedAt());
    }
}
