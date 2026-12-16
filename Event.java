package com.corporate.model;

import com.corporate.exception.InvalidDomainDataException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

/** Demonstrates: Interface implementation (Publishable), this() constructor chaining, and overriding. */
@Entity
@Table(name = "events")
public class Event implements Publishable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, length = 140)
    private String location;

    @Column(nullable = false, length = 1500)
    private String description;

    @Column(nullable = false)
    private LocalDate eventDate;

    @Column(nullable = false)
    private boolean published;

    private Instant publishedAt;

    protected Event() {
        // Required by JPA
    }

    public Event(String title, String location, String description, LocalDate eventDate) {
        // this() constructor chaining to full constructor
        this(title, location, description, eventDate, false);
    }

    public Event(String title, String location, String description, LocalDate eventDate, boolean published) {
        this.setTitle(title);
        this.setLocation(location);
        this.setDescription(description);
        this.setEventDate(eventDate);
        if (published) {
            this.publish();
        } else {
            this.published = false;
        }
    }

    // @Override: Publishable contract returning entity id
    @Override
    public Long getId() {
        return this.id;
    }

    // @Override: Publishable contract returning event headline
    @Override
    public String getHeadline() {
        return this.title;
    }

    // @Override: Publishable contract returning event summary
    @Override
    public String getSummary() {
        return this.eventDate + " @ " + this.location + " — " + this.description;
    }

    // @Override: Publishable contract identifying publication type
    @Override
    public String getPublicationType() {
        return "EVENT";
    }

    // @Override: Publishable contract checking publication status
    @Override
    public boolean isPublished() {
        return this.published;
    }

    // @Override: Publishable contract transitioning event to published state
    @Override
    public void publish() {
        this.published = true;
        if (this.publishedAt == null) {
            this.publishedAt = Instant.now();
        }
    }

    // @Override: Publishable contract producing polymorphic display line
    @Override
    public String formatPublicationLine() {
        String state = this.published ? "PUBLISHED" : "DRAFT";
        return "[EVENT][" + this.eventDate + "][" + state + "] " + this.title + " @ " + this.location;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().length() < 3) {
            throw new InvalidDomainDataException("Event title must be at least 3 characters.");
        }
        this.title = title.trim();
    }

    public String getLocation() {
        return this.location;
    }

    public void setLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new InvalidDomainDataException("Event location must not be blank.");
        }
        this.location = location.trim();
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        if (description == null || description.trim().length() < 5) {
            throw new InvalidDomainDataException("Event description must be at least 5 characters.");
        }
        this.description = description.trim();
    }

    public LocalDate getEventDate() {
        return this.eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        if (eventDate == null) {
            throw new InvalidDomainDataException("Event date must not be null.");
        }
        this.eventDate = eventDate;
    }

    public Instant getPublishedAt() {
        return this.publishedAt;
    }
}
