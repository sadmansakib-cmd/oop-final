package com.corporate.model;

import com.corporate.exception.InvalidDomainDataException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Demonstrates: Interface implementation (Publishable), encapsulation, this() constructor chaining, and overriding. */
@Entity
@Table(name = "news_items")
public class News implements Publishable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(nullable = false, length = 100)
    private String authorName;

    @Column(nullable = false)
    private boolean published;

    private Instant publishedAt;

    @Column(nullable = false)
    private Instant createdAt;

    protected News() {
        // Required by JPA
    }

    public News(String title, String category, String content) {
        // this() constructor chaining to full constructor
        this(title, category, content, "Corporate Communications Desk", false);
    }

    public News(String title, String category, String content, String authorName, boolean published) {
        this.setTitle(title);
        this.setCategory(category);
        this.setContent(content);
        this.setAuthorName(authorName);
        this.createdAt = Instant.now();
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

    // @Override: Publishable contract returning news headline
    @Override
    public String getHeadline() {
        return this.title;
    }

    // @Override: Publishable contract returning concise summary
    @Override
    public String getSummary() {
        if (this.content.length() <= 140) {
            return this.content;
        }
        return this.content.substring(0, 137) + "...";
    }

    // @Override: Publishable contract identifying publication type
    @Override
    public String getPublicationType() {
        return "NEWS";
    }

    // @Override: Publishable contract checking publication status
    @Override
    public boolean isPublished() {
        return this.published;
    }

    // @Override: Publishable contract transitioning item to published state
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
        return "[NEWS][" + this.category + "][" + state + "] " + this.title + " — by " + this.authorName;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().length() < 3) {
            throw new InvalidDomainDataException("News title must be at least 3 characters.");
        }
        this.title = title.trim();
    }

    public String getCategory() {
        return this.category;
    }

    public void setCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new InvalidDomainDataException("News category must not be blank.");
        }
        this.category = category.trim();
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        if (content == null || content.trim().length() < 10) {
            throw new InvalidDomainDataException("News content must be at least 10 characters.");
        }
        this.content = content.trim();
    }

    public String getAuthorName() {
        return this.authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = (authorName == null || authorName.isBlank())
                ? "Corporate Communications Desk"
                : authorName.trim();
    }

    public Instant getPublishedAt() {
        return this.publishedAt;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }
}
