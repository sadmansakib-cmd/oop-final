package com.corporate.network;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;

/** Demonstrates: Unit testing NotificationService thread-safe broadcast and ClientHandler disconnect cleanup. */
class NotificationServiceTest {

    @Test
    void broadcastDeliversFormattedNewsAndRemovesClosedHandlers() throws Exception {
        NotificationService notificationService = new NotificationService();
        ExecutorService executor = Executors.newCachedThreadPool();

        try (ServerSocket serverSocket = new ServerSocket(0)) {
            int port = serverSocket.getLocalPort();

            try (Socket clientSocketA = new Socket("localhost", port);
                    Socket serverSideA = serverSocket.accept();
                    Socket clientSocketB = new Socket("localhost", port);
                    Socket serverSideB = serverSocket.accept()) {

                ClientHandler handlerA = new ClientHandler(serverSideA, "test-client-1", notificationService);
                ClientHandler handlerB = new ClientHandler(serverSideB, "test-client-2", notificationService);

                notificationService.registerClient(handlerA);
                notificationService.registerClient(handlerB);
                executor.execute(handlerA);
                executor.execute(handlerB);

                BufferedReader readerA = new BufferedReader(
                        new InputStreamReader(clientSocketA.getInputStream(), StandardCharsets.UTF_8));
                BufferedReader readerB = new BufferedReader(
                        new InputStreamReader(clientSocketB.getInputStream(), StandardCharsets.UTF_8));

                assertThat(readerA.readLine()).startsWith("CONNECTED: test-client-1");
                assertThat(readerB.readLine()).startsWith("CONNECTED: test-client-2");
                assertThat(notificationService.getConnectedClientCount()).isEqualTo(2);

                int delivered = notificationService.broadcastNewsPublished("Quarterly\nSafety\rReport");
                assertThat(delivered).isEqualTo(2);
                assertThat(readerA.readLine()).isEqualTo("NEW_NEWS_PUBLISHED: Quarterly Safety Report");
                assertThat(readerB.readLine()).isEqualTo("NEW_NEWS_PUBLISHED: Quarterly Safety Report");

                // Simulate abrupt client A disconnect
                clientSocketA.close();
                Awaitility.await()
                        .atMost(Duration.ofSeconds(3))
                        .untilAsserted(() -> assertThat(notificationService.getConnectedClientCount()).isEqualTo(1));
                assertThat(notificationService.getConnectedClientIds()).containsExactly("test-client-2");

                int remainingDelivered = notificationService.broadcastNewsPublished("Second Headline");
                assertThat(remainingDelivered).isEqualTo(1);
                assertThat(readerB.readLine()).isEqualTo("NEW_NEWS_PUBLISHED: Second Headline");

                notificationService.disconnectAllClients();
                assertThat(notificationService.getConnectedClientCount()).isZero();
                assertThat(handlerA.isClosed()).isTrue();
                assertThat(handlerB.isClosed()).isTrue();
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
