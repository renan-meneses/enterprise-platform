package com.example.platform.shared.domain;

import java.util.UUID;

public final class CorrelationIdHolder {

    private static final ThreadLocal<String> CORRELATION_ID = new ThreadLocal<>();

    private CorrelationIdHolder() {}

    public static String get() {
        return CORRELATION_ID.get();
    }

    public static void set(String correlationId) {
        CORRELATION_ID.set(correlationId);
    }

    public static void clear() {
        CORRELATION_ID.remove();
    }

    public static String generate() {
        String id = UUID.randomUUID().toString();
        CORRELATION_ID.set(id);
        return id;
    }
}
