package com.parabank.config;

public final class TestConfig {
    private TestConfig() {}

    public static String value(String property, String environment, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) value = System.getenv(environment);
        return value == null || value.isBlank() ? fallback : value;
    }

    public static String baseUrl() {
        return value("baseUrl", "PARABANK_BASE_URL", "https://parabank.parasoft.com/parabank/index.htm");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(value("headless", "PARABANK_HEADLESS", "false"));
    }

    public static long actionDelayMillis() {
        String delay = value("actionDelayMs", "PARABANK_ACTION_DELAY_MS", "2000");
        try {
            long millis = Long.parseLong(delay);
            if (millis < 0) throw new NumberFormatException("Negative delay");
            return millis;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("actionDelayMs must be a non-negative integer", e);
        }
    }

    public static String username() {
        return value("username", "PARABANK_USERNAME", "parasoft");
    }

    public static String password() {
        return value("password", "PARABANK_PASSWORD", "demo");
    }

    public static boolean writesEnabled() {
        return Boolean.parseBoolean(value("allowWrites", "PARABANK_ALLOW_WRITES", "false"));
    }
}
