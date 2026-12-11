package com.torin.manager.dto;

import java.util.List;

public enum LogLevel {
    INFO(1),
    WARNING(2),
    ERROR(3),
    FATAL_ERROR(4);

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

    public List<String> esLevels() {
        return switch (this) {
            case INFO -> List.of("INFO", "WARNING", "ERROR", "FATAL_ERROR");
            case WARNING -> List.of("WARNING", "ERROR", "FATAL_ERROR");
            case ERROR -> List.of("ERROR", "FATAL_ERROR");
            case FATAL_ERROR -> List.of("FATAL_ERROR");
        };
    }
}
