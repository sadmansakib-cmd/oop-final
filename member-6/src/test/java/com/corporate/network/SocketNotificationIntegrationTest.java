package com.corporate.network;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.corporate.service.PortalDtos.LoginRequest;
import com.corporate.service.PortalDtos.LoginResponse;
import com.corporate.service.PortalDtos.NewsRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Demonstrates: Integration test for Spring Boot admin API news publishing and real TCP socket broadcast. */
@SpringBootTest(properties = "corporate.socket.port=0")
@AutoConfigureMockMvc
class SocketNotificationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SocketServer socketServer;

    @Autowired
    private NotificationService notificationService;

    @Test
    void adminPublishNewsBroadcastsToAllClientsAndSurvivesClientDisconnect() throws Exception {
        assertThat(this.socketServer.isRunning()).isTrue();
        int port = this.socketServer.getPort();
        assertThat(port).isPositive();

        // Unauthorized publish must be rejected by backend RoleAuthInterceptor
        NewsRequest unauthRequest = new NewsRequest(
                "Unauthorized News Title", "Corporate", "Unauthorized content for backend security test.", true);
        this.mockMvc.perform(post("/api/admin/news")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.objectMapper.writeValueAsString(unauthRequest)))
                .andExpect(status().isUnauthorized());

        // Login as seeded Admin
        MvcResult loginResult = this.mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.objectMapper.writeValueAsString(
                                new LoginRequest("admin@aegisgroup.com", "Admin@123"))))
                .andExpect(status().isOk())
                .andReturn();
        LoginResponse login = this.objectMapper.readValue(
                loginResult.getResponse().getContentAsString(), LoginResponse.class);
        assertThat(login.token()).isNotBlank();

        try (Socket clientOne = new Socket("localhost", port);
                Socket clientTwo = new Socket("localhost", port)) {
            clientOne.setSoTimeout(5000);
            clientTwo.setSoTimeout(5000);

            BufferedReader readerOne = new BufferedReader(
                    new InputStreamReader(clientOne.getInputStream(), StandardCharsets.UTF_8));
            BufferedReader readerTwo = new BufferedReader(
                    new InputStreamReader(clientTwo.getInputStream(), StandardCharsets.UTF_8));

            assertThat(readerOne.readLine()).startsWith("CONNECTED:");
            assertThat(readerTwo.readLine()).startsWith("CONNECTED:");
            assertThat(this.notificationService.getConnectedClientCount()).isEqualTo(2);

            // Publish immediately via Admin API
            NewsRequest publishNow = new NewsRequest(
                    "Phase 2 TCP Broadcast Live",
                    "Technology",
                    "Automated integration test verifying simultaneous TCP notification delivery.",
                    true);
            this.mockMvc.perform(post("/api/admin/news")
                            .header("Authorization", "Bearer " + login.token())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(this.objectMapper.writeValueAsString(publishNow)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.published").value(true));

            assertThat(readerOne.readLine()).isEqualTo("NEW_NEWS_PUBLISHED: Phase 2 TCP Broadcast Live");
            assertThat(readerTwo.readLine()).isEqualTo("NEW_NEWS_PUBLISHED: Phase 2 TCP Broadcast Live");

            // Disconnect first client and confirm server cleans up and survives
            clientOne.close();
            Awaitility.await()
                    .atMost(Duration.ofSeconds(3))
                    .untilAsserted(() -> assertThat(this.notificationService.getConnectedClientCount()).isEqualTo(1));

            // Publish draft news #5 (seeded as unpublished) via /publish endpoint
            this.mockMvc.perform(post("/api/admin/news/5/publish")
                            .header("Authorization", "Bearer " + login.token()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.published").value(true));

            assertThat(readerTwo.readLine())
                    .isEqualTo("NEW_NEWS_PUBLISHED: Annual Sustainability & ESG Impact Report Draft");
            assertThat(this.socketServer.isRunning()).isTrue();
        }
    }
}
