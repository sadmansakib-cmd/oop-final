package com.corporate.network;

import com.corporate.config.AppConstants;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

/** Demonstrates: Real TCP ServerSocket, ExecutorService thread pool, and Spring SmartLifecycle management. */
@Component
public class SocketServer implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(SocketServer.class);

    private final NotificationService notificationService;
    private final int configuredPort;
    private final boolean enabled;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicInteger clientSequence = new AtomicInteger(0);
    private final AtomicInteger threadSequence = new AtomicInteger(0);

    private volatile ServerSocket serverSocket;
    private volatile ExecutorService clientExecutor;
    private volatile Thread acceptThread;

    public SocketServer(
            NotificationService notificationService,
            @Value("${corporate.socket.port:" + AppConstants.DEFAULT_TCP_PORT + "}") int configuredPort,
            @Value("${corporate.socket.enabled:true}") boolean enabled) {
        this.notificationService = notificationService;
        this.configuredPort = configuredPort;
        this.enabled = enabled;
    }

    // @Override: SmartLifecycle start hook opening ServerSocket and starting accept loop
    @Override
    public synchronized void start() {
        if (!this.enabled) {
            log.info("TCP SocketServer is disabled via corporate.socket.enabled=false");
            return;
        }
        if (!this.running.compareAndSet(false, true)) {
            return;
        }

        try {
            ServerSocket server = new ServerSocket();
            server.setReuseAddress(true);
            server.bind(new InetSocketAddress(this.configuredPort));
            this.serverSocket = server;

            ThreadFactory handlerThreadFactory = runnable -> {
                Thread thread = new Thread(
                        runnable, "tcp-client-handler-" + this.threadSequence.incrementAndGet());
                thread.setDaemon(false);
                return thread;
            };
            this.clientExecutor = Executors.newCachedThreadPool(handlerThreadFactory);

            // Interface call: Runnable target executed by dedicated acceptor thread
            this.acceptThread = new Thread(this::acceptLoop, "tcp-socket-acceptor");
            this.acceptThread.setDaemon(false);
            this.acceptThread.start();

            log.info("TCP SocketServer listening on port {}", getPort());
        } catch (IOException ex) {
            this.running.set(false);
            closeServerSocket();
            throw new IllegalStateException(
                    "Failed to start TCP SocketServer on port " + this.configuredPort, ex);
        }
    }

    // @Override: SmartLifecycle stop hook gracefully shutting down clients, ServerSocket, and ExecutorService
    @Override
    public synchronized void stop() {
        if (!this.running.compareAndSet(true, false)) {
            return;
        }
        log.info("Stopping TCP SocketServer on port {}...", getPort());
        closeServerSocket();
        this.notificationService.disconnectAllClients();

        ExecutorService executor = this.clientExecutor;
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(3, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                executor.shutdownNow();
            }
            this.clientExecutor = null;
        }

        Thread acceptor = this.acceptThread;
        if (acceptor != null) {
            acceptor.interrupt();
            try {
                acceptor.join(2000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            this.acceptThread = null;
        }
        log.info("TCP SocketServer stopped.");
    }

    // @Override: SmartLifecycle async stop callback delegation
    @Override
    public void stop(Runnable callback) {
        stop();
        callback.run();
    }

    // @Override: SmartLifecycle running state query
    @Override
    public boolean isRunning() {
        return this.running.get();
    }

    // @Override: SmartLifecycle auto-startup flag
    @Override
    public boolean isAutoStartup() {
        return this.enabled;
    }

    public int getPort() {
        ServerSocket server = this.serverSocket;
        if (server != null && !server.isClosed() && server.getLocalPort() > 0) {
            return server.getLocalPort();
        }
        return this.configuredPort;
    }

    private void acceptLoop() {
        while (this.running.get()) {
            ServerSocket server = this.serverSocket;
            if (server == null || server.isClosed()) {
                break;
            }
            try {
                Socket clientSocket = server.accept();
                String clientId = "client-" + this.clientSequence.incrementAndGet()
                        + "-" + clientSocket.getPort();
                log.info("Accepted TCP connection {} from {}", clientId, clientSocket.getRemoteSocketAddress());

                ClientHandler handler = new ClientHandler(clientSocket, clientId, this.notificationService);
                this.notificationService.registerClient(handler);

                ExecutorService executor = this.clientExecutor;
                if (executor == null || executor.isShutdown()) {
                    handler.close();
                    break;
                }
                try {
                    // Interface call: submit Runnable ClientHandler to ExecutorService
                    executor.execute(handler);
                } catch (RejectedExecutionException ex) {
                    log.warn("Rejected TCP client {} because executor is shutting down", clientId);
                    handler.close();
                }
            } catch (SocketException ex) {
                if (this.running.get()) {
                    log.warn("SocketServer accept interrupted: {}", ex.getMessage());
                }
                break;
            } catch (IOException ex) {
                if (this.running.get()) {
                    log.error("Error accepting TCP client connection: {}", ex.getMessage(), ex);
                }
            }
        }
    }

    private void closeServerSocket() {
        ServerSocket server = this.serverSocket;
        if (server != null && !server.isClosed()) {
            try {
                server.close();
            } catch (IOException ignored) {
                // Best-effort close on shutdown
            }
        }
        this.serverSocket = null;
    }
}
