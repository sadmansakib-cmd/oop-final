package com.corporate.service;

import com.corporate.exception.ResourceNotFoundException;
import com.corporate.model.Event;
import com.corporate.model.Publishable;
import com.corporate.repository.EventRepository;
import com.corporate.service.PortalDtos.EventRequest;
import com.corporate.service.PortalDtos.EventResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Demonstrates: Service layer publishing corporate Events via Publishable interface. */
@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional(readOnly = true)
    public List<EventResponse> listEvents(boolean includeDrafts) {
        List<Event> events = includeDrafts
                ? this.eventRepository.findAllByOrderByEventDateAsc()
                : this.eventRepository.findByPublishedTrueOrderByEventDateAsc();
        return events.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EventResponse getById(Long id, boolean includeDrafts) {
        Event event = findEventOrThrow(id);
        if (!includeDrafts && !event.isPublished()) {
            throw new ResourceNotFoundException("Published event not found with id: " + id);
        }
        return toResponse(event);
    }

    @Transactional
    public EventResponse createEvent(EventRequest request) {
        boolean publishNow = Boolean.TRUE.equals(request.publishImmediately());
        Event event = new Event(
                request.title(),
                request.location(),
                request.description(),
                request.eventDate(),
                publishNow);
        return toResponse(this.eventRepository.save(event));
    }

    @Transactional
    public EventResponse updateEvent(Long id, EventRequest request) {
        Event event = findEventOrThrow(id);
        event.setTitle(request.title());
        event.setLocation(request.location());
        event.setDescription(request.description());
        event.setEventDate(request.eventDate());
        if (Boolean.TRUE.equals(request.publishImmediately()) && !event.isPublished()) {
            Publishable publishable = event;
            // Interface call: runtime dispatch through Publishable contract
            publishable.publish();
        }
        return toResponse(this.eventRepository.save(event));
    }

    @Transactional
    public EventResponse publishEvent(Long id) {
        Event event = findEventOrThrow(id);
        Publishable publishable = event;
        // Interface call: runtime dispatch through Publishable contract
        publishable.publish();
        return toResponse(this.eventRepository.save(event));
    }

    @Transactional
    public void deleteEvent(Long id) {
        Event event = findEventOrThrow(id);
        this.eventRepository.delete(event);
    }

    private Event findEventOrThrow(Long id) {
        return this.eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
    }

    private EventResponse toResponse(Event event) {
        Publishable publishable = event;
        // Interface call: formatPublicationLine via Publishable interface
        String formattedLine = publishable.formatPublicationLine();
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getLocation(),
                event.getDescription(),
                event.getEventDate(),
                event.isPublished(),
                event.getPublishedAt(),
                formattedLine);
    }
}
