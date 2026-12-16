package com.corporate.repository;

import com.corporate.model.Event;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Demonstrates: Spring Data JPA repository interface for Event entities. */
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByPublishedTrueOrderByEventDateAsc();

    List<Event> findAllByOrderByEventDateAsc();
}
