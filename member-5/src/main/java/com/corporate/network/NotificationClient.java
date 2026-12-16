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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicBoolean;

/** Demonstrates: Standalone TCP Socket client with main(), Runnable stdin listener, and clean resource disposal. */
public class NotificationClient {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String host;
    private final int port;
    private final AtomicBoolean running = new AtomicBoolean(true);

    public NotificationClient(String host, int port) {
        this.host = (host == null || host.isBlank()) ? "localhost" : host.trim();
        this.port = port;
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = AppConstants.DEFAULT_TCP_PORT;
        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException ex) {
                System.err.println("Invalid port '" + args[1] + "'. Usage: NotificationClient [host] [port]");
                System.exit(1);
                return;
            }
        }
        new NotificationClient(host, port).start();
    }

    public void start() {
        printLine("Connecting to TCP notification server at " + this.host + ":" + this.port + "...");
        try (Socket socket = new Socket(this.host, this.port);
                BufferedReader serverReader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                BufferedWriter serverWriter = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {

            printLine("Connected to " + socket.getRemoteSocketAddress() + ". Waiting for news broadcasts...");

            Thread shutdownHook = new Thread(() -> {
                this.running.set(false);
                closeQuietly(socket);
            }, "notification-client-shutdown");
            Runtime.getRuntime().addShutdownHook(shutdownHook);

            // Optional interactive stdin thread (daemon so non-interactive / redirected stdin never blocks exit)
            Thread stdinThread = new Thread(() -> readInteractiveCommands(serverWriter, socket), "client-stdin");
            stdinThread.setDaemon(true);
            stdinThread.start();

            String message;
            while (this.running.get() && (message = serverReader.readLine()) != null) {
                printLine("[RECEIVED] " + message);
            }

            if (this.running.get()) {
                printLine("Server closed the TCP connection.");
            }
            try {
                Runtime.getRuntime().removeShutdownHook(shutdownHook);
            } catch (IllegalStateException ignored) {
                // JVM shutdown already in progress
            }
        } catch (IOException ex) {
            if (this.running.get()) {
                System.err.println(timestamp() + " [NotificationClient] Connection error: " + ex.getMessage());
                System.exit(1);
            }
        }
    }

    private void readInteractiveCommands(BufferedWriter serverWriter, Socket socket) {
        try {
            BufferedReader stdin = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            String input;
            while (this.running.get() && (input = stdin.readLine()) != null) {
                String trimmed = input.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                serverWriter.write(trimmed);
                serverWriter.newLine();
                serverWriter.flush();
                if ("QUIT".equalsIgnoreCase(trimmed) || "EXIT".equalsIgnoreCase(trimmed)) {
                    this.running.set(false);
                    closeQuietly(socket);
                    break;
                }
            }
        } catch (IOException ignored) {
            // Stdin unavailable or socket closed
        }
    }

    private static void printLine(String text) {
        System.out.println(timestamp() + " [NotificationClient] " + text);
        System.out.flush();
    }

    private static String timestamp() {
        return "[" + LocalTime.now().format(TIME_FMT) + "]";
    }

    private static void closeQuietly(Closeable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (IOException ignored) {
                // Ignore close failures during shutdown
            }
        }
    }
}
