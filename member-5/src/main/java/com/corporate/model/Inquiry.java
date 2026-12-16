package com.corporate.model;

import com.corporate.exception.InvalidDomainDataException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Demonstrates: Domain entity encapsulation and validated state transitions for customer inquiries. */
@Entity
@Table(name = "inquiries")
public class Inquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String senderName;

    @Column(nullable = false, length = 160)
    private String senderEmail;

    @Column(length = 120)
    private String organization;

    @Column(nullable = false, length = 160)
    private String subject;

    @Column(nullable = false, length = 1500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private InquiryStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    protected Inquiry() {
        // Required by JPA
    }

    public Inquiry(String senderName, String senderEmail, String organization, String subject, String message) {
        this.setSenderName(senderName);
        this.setSenderEmail(senderEmail);
        this.organization = (organization == null) ? "" : organization.trim();
        this.setSubject(subject);
        this.setMessage(message);
        this.status = InquiryStatus.NEW;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return this.id;
    }

    public String getSenderName() {
        return this.senderName;
    }

    public void setSenderName(String senderName) {
        if (senderName == null || senderName.trim().length() < 2) {
            throw new InvalidDomainDataException("Sender name must be at least 2 characters.");
        }
        this.senderName = senderName.trim();
    }

    public String getSenderEmail() {
        return this.senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        if (senderEmail == null || !senderEmail.contains("@")) {
            throw new InvalidDomainDataException("Sender email must be valid.");
        }
        this.senderEmail = senderEmail.trim().toLowerCase();
    }

    public String getOrganization() {
        return this.organization;
    }

    public void setOrganization(String organization) {
        this.organization = (organization == null) ? "" : organization.trim();
    }

    public String getSubject() {
        return this.subject;
    }

    public void setSubject(String subject) {
        if (subject == null || subject.trim().length() < 3) {
            throw new InvalidDomainDataException("Subject must be at least 3 characters.");
        }
        this.subject = subject.trim();
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        if (message == null || message.trim().length() < 5) {
            throw new InvalidDomainDataException("Message must be at least 5 characters.");
        }
        this.message = message.trim();
    }

    public InquiryStatus getStatus() {
        return this.status;
    }

    public void setStatus(InquiryStatus status) {
        if (status == null) {
            throw new InvalidDomainDataException("Inquiry status cannot be null.");
        }
        this.status = status;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }
}
