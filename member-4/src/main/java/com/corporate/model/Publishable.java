package com.corporate.model;

/** Demonstrates: Interface contract enabling runtime polymorphism across News and Event. */
public interface Publishable {

    Long getId();

    String getHeadline();

    String getSummary();

    String getPublicationType();

    boolean isPublished();

    void publish();

    String formatPublicationLine();
}
