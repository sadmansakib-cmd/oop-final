package com.corporate.controller;

import com.corporate.config.RequireRole;
import com.corporate.config.RoleAuthInterceptor;
import com.corporate.model.Role;
import com.corporate.network.NotificationService;
import com.corporate.network.SocketServer;
import com.corporate.service.AuthService;
import com.corporate.service.AuthService.AuthenticatedUser;
import com.corporate.service.CorporateTaskThread;
import com.corporate.service.EventService;
import com.corporate.service.NewsService;
import com.corporate.service.PortalDtos.EventRequest;
import com.corporate.service.PortalDtos.EventResponse;
import com.corporate.service.PortalDtos.NewsRequest;
import com.corporate.service.PortalDtos.NewsResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Demonstrates: Role-protected admin controller publishing News/Events and reporting TCP socket state. */
@RestController
@RequestMapping("/api/admin")
@RequireRole({Role.ADMIN, Role.EDITOR})
public class AdminNewsController {

    private final NewsService newsService;
    private final EventService eventService;
    private final AuthService authService;
    private final SocketServer socketServer;
    private final NotificationService notificationService;

    public AdminNewsController(
            NewsService newsService,
            EventService eventService,
            AuthService authService,
            SocketServer socketServer,
            NotificationService notificationService) {
        this.newsService = newsService;
        this.eventService = eventService;
        this.authService = authService;
        this.socketServer = socketServer;
        this.notificationService = notificationService;
    }

    @GetMapping("/news")
    public List<NewsResponse> listAllNewsIncludingDrafts() {
        return this.newsService.listNews(true);
    }

    @PostMapping("/news")
    public ResponseEntity<NewsResponse> createNews(
            @Valid @RequestBody NewsRequest request,
            HttpServletRequest httpRequest) {
        String author = resolveAuthorName(httpRequest);
        NewsResponse created = this.newsService.createNews(request, author);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/news/{id}")
    public NewsResponse updateNews(@PathVariable Long id, @Valid @RequestBody NewsRequest request) {
        return this.newsService.updateNews(id, request);
    }

    @PostMapping("/news/{id}/publish")
    public NewsResponse publishNews(@PathVariable Long id) {
        return this.newsService.publishNews(id);
    }

    @DeleteMapping("/news/{id}")
    @RequireRole(Role.ADMIN)
    public ResponseEntity<Void> deleteNews(@PathVariable Long id) {
        this.newsService.deleteNews(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/events")
    public List<EventResponse> listAllEventsIncludingDrafts() {
        return this.eventService.listEvents(true);
    }

    @PostMapping("/events")
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody EventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.eventService.createEvent(request));
    }

    @PutMapping("/events/{id}")
    public EventResponse updateEvent(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return this.eventService.updateEvent(id, request);
    }

    @PostMapping("/events/{id}/publish")
    public EventResponse publishEvent(@PathVariable Long id) {
        return this.eventService.publishEvent(id);
    }

    @DeleteMapping("/events/{id}")
    @RequireRole(Role.ADMIN)
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        this.eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/notifications/status")
    public Map<String, Object> notificationStatus() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("socketServerRunning", this.socketServer.isRunning());
        info.put("port", this.socketServer.getPort());
        info.put("connectedClientCount", this.notificationService.getConnectedClientCount());
        info.put("connectedClientIds", this.notificationService.getConnectedClientIds());
        info.put("totalBroadcastsSent", this.notificationService.getTotalBroadcastsSent());
        info.put("asyncAuditCompletedCount", CorporateTaskThread.getCompletedTaskCount());
        info.put("recentAuditLog", CorporateTaskThread.getAuditLogSnapshot());
        return info;
    }

    private String resolveAuthorName(HttpServletRequest request) {
        Object attr = request.getAttribute(RoleAuthInterceptor.REQUEST_AUTH_ATTR);
        if (attr instanceof AuthenticatedUser user) {
            return user.fullName();
        }
        return this.authService.requireAuthenticated(request).fullName();
    }
}
