package com.corporate.service;

import com.corporate.model.Publishable;
import com.corporate.repository.EventRepository;
import com.corporate.repository.NewsRepository;
import com.corporate.service.PortalDtos.PublicationDto;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Demonstrates: Runtime polymorphism by aggregating News and Event as Publishable references. */
@Service
public class PublicationService {

    private final NewsRepository newsRepository;
    private final EventRepository eventRepository;

    public PublicationService(NewsRepository newsRepository, EventRepository eventRepository) {
        this.newsRepository = newsRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional(readOnly = true)
    public List<PublicationDto> listPublishedStream() {
        List<Publishable> items = new ArrayList<>();
        items.addAll(this.newsRepository.findByPublishedTrueOrderByPublishedAtDesc());
        items.addAll(this.eventRepository.findByPublishedTrueOrderByEventDateAsc());

        return items.stream()
                .map(this::toPolymorphicDto)
                .toList();
    }

    private PublicationDto toPolymorphicDto(Publishable item) {
        // Interface calls: runtime polymorphism across News and Event
        return new PublicationDto(
                item.getId(),
                item.getPublicationType(),
                item.getHeadline(),
                item.getSummary(),
                item.isPublished(),
                item.formatPublicationLine());
    }
}
