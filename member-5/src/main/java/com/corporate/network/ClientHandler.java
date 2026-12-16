package com.corporate.network;

import com.corporate.config.AppConstants;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Demonstrates: Runnable worker per TCP client, encapsulation, synchronization, and resource cleanup. */
public class ClientHandler implements Runnable, Closeable {

    private static final Logger log = LoggerFactory.getLogger(ClientHandler.class);

    private final Socket socket;
    private final String clientId;
    private final NotificationService notificationService;
    private final BufferedReader reader;
    private final BufferedWriter writer;
    private final Object writeLock = new Object();
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public ClientHandler(Socket socket, String clientId, NotificationService notificationService)
            throws IOException {
        this.socket = socket;
        this.clientId = clientId;
        this.notificationService = notificationService;
        this.reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.writer = new BufferedWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
    }

    public String getClientId() {
        return this.clientId;
    }

    public boolean isClosed() {
        return this.closed.get() || this.socket.isClosed();
    }

    // @Override: Runnable entry point executed on ExecutorService worker thread
    @Override
    public void run() {
        try {
            sendMessage("CONNECTED: " + this.clientId + " | " + AppConstants.APP_NAME);
            String line;
            while (!this.closed.get() && (line = this.reader.readLine()) != null) {
                String command = line.trim();
                if ("PING".equalsIgnoreCase(command)) {
                    sendMessage("PONG");
                } else if ("QUIT".equalsIgnoreCase(command) || "EXIT".equalsIgnoreCase(command)) {
                    sendMessage("GOODBYE: " + this.clientId);
                    break;
                }
            }
            if (!this.closed.get()) {
                log.info("TCP client {} closed the connection cleanly", this.clientId);
            }
        } catch (IOException ex) {
            if (!this.closed.get()) {
                log.info("TCP client {} disconnected unexpectedly: {}", this.clientId, ex.getMessage());
            }
        } finally {
            close();
        }
    }

    public boolean sendMessage(String message) {
        if (isClosed()) {
            return false;
        }
        synchronized (this.writeLock) {
            if (isClosed()) {
                return false;
            }
            try {
                this.writer.write(message);
                this.writer.newLine();
                this.writer.flush();
                return true;
            } catch (IOException ex) {
                log.warn("Failed sending message to {}: {}", this.clientId, ex.getMessage());
                close();
                return false;
            }
        }
    }

    // @Override: Closeable contract ensuring idempotent socket/stream cleanup and unregistration
    @Override
    public void close() {
        if (!this.closed.compareAndSet(false, true)) {
            return;
        }
        this.notificationService.unregisterClient(this);
        closeQuietly(this.socket);
        closeQuietly(this.reader);
        closeQuietly(this.writer);
    }

    private void closeQuietly(Closeable resource) {
        if (resource == null) {
            return;
        }
        try {
            resource.close();
        } catch (IOException ignored) {
            // Best-effort resource cleanup on disconnect or shutdown
        }
    }
}
