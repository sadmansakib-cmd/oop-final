package com.corporate.controller;

import com.corporate.config.AppConstants;
import com.corporate.model.User;
import com.corporate.network.NotificationService;
import com.corporate.network.SocketServer;
import com.corporate.service.CorporateTaskThread;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Demonstrates: Spring REST controller exposing application health and TCP socket telemetry. */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final SocketServer socketServer;
    private final NotificationService notificationService;

    public HealthController(SocketServer socketServer, NotificationService notificationService) {
        this.socketServer = socketServer;
        this.notificationService = notificationService;
    }

    @GetMapping
    public Map<String, Object> health() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("status", "UP");
        status.put("application", AppConstants.APP_NAME);
        status.put("disclaimer", AppConstants.DISCLAIMER);
        status.put("socketServerRunning", this.socketServer.isRunning());
        status.put("socketPort", this.socketServer.getPort());
        status.put("connectedClients", this.notificationService.getConnectedClientCount());
        status.put("totalBroadcastsSent", this.notificationService.getTotalBroadcastsSent());
        status.put("asyncAuditTasksCompleted", CorporateTaskThread.getCompletedTaskCount());
        status.put("createdUsersCount", User.getCreatedUserCount());
        return status;
    }
}
