package com.corporate.service;

import com.corporate.exception.ResourceNotFoundException;
import com.corporate.model.News;
import com.corporate.model.Publishable;
import com.corporate.network.NotificationService;
import com.corporate.repository.NewsRepository;
import com.corporate.service.PortalDtos.NewsRequest;
import com.corporate.service.PortalDtos.NewsResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Demonstrates: Method overloading (searchNews), interface polymorphism (Publishable), and Thread usage. */
@Service
public class NewsService {

    private final NewsRepository newsRepository;
    private final NotificationService notificationService;

    public NewsService(NewsRepository newsRepository, NotificationService notificationService) {
        this.newsRepository = newsRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<NewsResponse> listNews(boolean includeDrafts) {
        List<News> items = includeDrafts
                ? this.newsRepository.findAllByOrderByCreatedAtDesc()
                : this.newsRepository.findByPublishedTrueOrderByPublishedAtDesc();
        return items.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public NewsResponse getById(Long id, boolean includeDrafts) {
        News news = findNewsOrThrow(id);
        if (!includeDrafts && !news.isPublished()) {
            throw new ResourceNotFoundException("Published news not found with id: " + id);
        }
        return toResponse(news);
    }

    @Transactional(readOnly = true)
    public List<NewsResponse> searchNews(String keyword) {
        String normalized = (keyword == null) ? "" : keyword.trim();
        if (normalized.isEmpty()) {
            return listNews(false);
        }
        return this.newsRepository.searchPublishedByKeyword(normalized).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NewsResponse> searchNews(String keyword, String category) {
        if (category == null || category.isBlank()) {
            return searchNews(keyword);
        }
        String normalizedKeyword = (keyword == null) ? "" : keyword.trim();
        return this.newsRepository.searchPublishedByKeywordAndCategory(normalizedKeyword, category.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public NewsResponse createNews(NewsRequest request, String authorName) {
        boolean publishNow = Boolean.TRUE.equals(request.publishImmediately());
        News news = new News(
                request.title(),
                request.category(),
                request.content(),
                authorName,
                publishNow);
        News saved = this.newsRepository.save(news);
        if (publishNow) {
            recordAsyncAudit("NEWS_PUBLISHED", saved.getTitle());
            notifyAfterCommit(saved.getTitle());
        }
        return toResponse(saved);
    }

    @Transactional
    public NewsResponse updateNews(Long id, NewsRequest request) {
        News news = findNewsOrThrow(id);
        boolean wasPublished = news.isPublished();
        news.setTitle(request.title());
        news.setCategory(request.category());
        news.setContent(request.content());
        boolean publishNow = Boolean.TRUE.equals(request.publishImmediately());
        if (publishNow && !wasPublished) {
            Publishable publishable = news;
            // Interface call: runtime dispatch through Publishable contract
            publishable.publish();
            News saved = this.newsRepository.save(news);
            recordAsyncAudit("NEWS_PUBLISHED", publishable.getHeadline());
            notifyAfterCommit(publishable.getHeadline());
            return toResponse(saved);
        }
        return toResponse(this.newsRepository.save(news));
    }

    @Transactional
    public NewsResponse publishNews(Long id) {
        News news = findNewsOrThrow(id);
        Publishable publishable = news;
        // Interface call: runtime dispatch through Publishable contract
        publishable.publish();
        News saved = this.newsRepository.save(news);
        recordAsyncAudit("NEWS_PUBLISHED", publishable.getHeadline());
        notifyAfterCommit(publishable.getHeadline());
        return toResponse(saved);
    }

    @Transactional
    public void deleteNews(Long id) {
        News news = findNewsOrThrow(id);
        this.newsRepository.delete(news);
    }

    private News findNewsOrThrow(Long id) {
        return this.newsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("News not found with id: " + id));
    }

    private void recordAsyncAudit(String label, String detail) {
        CorporateTaskThread worker = new CorporateTaskThread(label, detail);
        worker.start();
    }

    private void notifyAfterCommit(String newsTitle) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                // @Override: TransactionSynchronization hook so TCP clients are notified only after DB commit
                @Override
                public void afterCommit() {
                    NewsService.this.notificationService.broadcastNewsPublished(newsTitle);
                }
            });
        } else {
            this.notificationService.broadcastNewsPublished(newsTitle);
        }
    }

    private NewsResponse toResponse(News news) {
        Publishable publishable = news;
        // Interface call: formatPublicationLine via Publishable interface
        String formattedLine = publishable.formatPublicationLine();
        return new NewsResponse(
                news.getId(),
                news.getTitle(),
                news.getCategory(),
                news.getContent(),
                news.getAuthorName(),
                news.isPublished(),
                news.getPublishedAt(),
                news.getCreatedAt(),
                formattedLine);
    }
}
