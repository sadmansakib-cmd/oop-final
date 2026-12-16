package com.corporate.network;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Demonstrates: Thread-safe observer registry, composition of ClientHandlers, and broadcast messaging. */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    public static final String NEWS_EVENT_PREFIX = "NEW_NEWS_PUBLISHED: ";

    // Composition: NotificationService manages active ClientHandler connections in a thread-safe list
    private final CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private final AtomicInteger totalBroadcastsSent = new AtomicInteger(0);

    public void registerClient(ClientHandler client) {
        if (client == null) {
            return;
        }
        if (this.clients.addIfAbsent(client)) {
            log.info("Registered TCP client {} (active clients: {})", client.getClientId(), this.clients.size());
        }
    }

    public void unregisterClient(ClientHandler client) {
        if (client == null) {
            return;
        }
        if (this.clients.remove(client)) {
            log.info("Unregistered TCP client {} (active clients: {})", client.getClientId(), this.clients.size());
        }
    }

    public int getConnectedClientCount() {
        return this.clients.size();
    }

    public List<String> getConnectedClientIds() {
        return this.clients.stream()
                .map(ClientHandler::getClientId)
                .toList();
    }

    public int getTotalBroadcastsSent() {
        return this.totalBroadcastsSent.get();
    }

    public int broadcastNewsPublished(String newsTitle) {
        String safeTitle = sanitizeSingleLine(newsTitle);
        String payload = NEWS_EVENT_PREFIX + safeTitle;
        return broadcast(payload);
    }

    public int broadcast(String message) {
        String payload = sanitizeSingleLine(message);
        int delivered = 0;
        for (ClientHandler client : this.clients) {
            if (client.sendMessage(payload)) {
                delivered++;
            } else {
                // Clean up disconnected or broken client detected during write
                client.close();
            }
        }
        this.totalBroadcastsSent.incrementAndGet();
        log.info("Broadcasted '{}' to {}/{} connected TCP client(s)", payload, delivered, this.clients.size());
        return delivered;
    }

    public void disconnectAllClients() {
        for (ClientHandler client : List.copyOf(this.clients)) {
            client.close();
        }
        this.clients.clear();
    }

    private String sanitizeSingleLine(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace('\r', ' ').replace('\n', ' ').trim();
    }
}
