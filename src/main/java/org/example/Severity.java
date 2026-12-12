package org.example;

public enum Severity {

    CRITICAL(1),
    HIGH(2),
    MEDIUM(3),
    LOW(4);

    private final int priority;

    Severity(int priority) {
        this.priority = priority;
    }

    public int getPriority() {
        return priority;
    }

    public static Severity fromString(String value) {
        return Severity.valueOf(value.trim().toUpperCase());
    }
}

