package com.torin.writer.dto;

public enum LogLevel {
    INFO(1),
    ERROR(3);

    private final int priority;

    LogLevel(int priority) {
        this.priority = priority;
    }

    public int priority() {
        return priority;
    }

    public static LogLevel from(String value) {
        if (value == null)
            return LogLevel.INFO;
        try {
            return LogLevel.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return LogLevel.INFO;
        }
    }
}
