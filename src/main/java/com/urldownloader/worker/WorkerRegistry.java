package com.urldownloader.worker;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class WorkerRegistry {

    private static final Map<String, WorkerStatus> WORKERS = new ConcurrentHashMap<>();

    private WorkerRegistry() {
    }

    public static void register(String name, WorkerStatus status) {
        if (name != null && status != null) {
            WORKERS.put(name, status);
        }
    }

    public static Collection<WorkerStatus> getAll() {
        return WORKERS.values();
    }
}
