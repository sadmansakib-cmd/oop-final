package com.corporate.service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/** Demonstrates: Thread subclassing, @Override run(), and thread-safe shared state. */
public class CorporateTaskThread extends Thread {

    private static final CopyOnWriteArrayList<String> AUDIT_LOG = new CopyOnWriteArrayList<>();
    private static final AtomicInteger COMPLETED_TASKS = new AtomicInteger(0);

    private final String taskLabel;
    private final String detail;

    public CorporateTaskThread(String taskLabel, String detail) {
        // super() chaining to Thread constructor with descriptive thread name
        super("corporate-worker-" + taskLabel);
        this.taskLabel = taskLabel;
        this.detail = detail;
    }

    // @Override: Thread entry point executed asynchronously when start() is invoked
    @Override
    public void run() {
        String entry = Instant.now() + " [" + Thread.currentThread().getName() + "] "
                + this.taskLabel + ": " + this.detail;
        AUDIT_LOG.add(entry);
        COMPLETED_TASKS.incrementAndGet();
    }

    public static List<String> getAuditLogSnapshot() {
        return List.copyOf(AUDIT_LOG);
    }

    public static int getCompletedTaskCount() {
        return COMPLETED_TASKS.get();
    }
}
