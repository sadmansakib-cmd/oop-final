package com.corporate.config;

/** Demonstrates: Final class and static final corporate constants across the application. */
public final class AppConstants {

    public static final String APP_NAME = "Aegis Consolidated Industries";
    public static final String DISCLAIMER =
            "Aegis Consolidated Industries — Healthcare, Consumer Essentials, Agribusiness & Retail.";
    public static final int DEFAULT_TCP_PORT = 9090;
    public static final String AUTH_HEADER_BEARER_PREFIX = "Bearer ";
    public static final String AUTH_HEADER_TOKEN = "X-Auth-Token";
    public static final String SESSION_USER_ATTR = "CORPORATE_AUTH_USER";

    private AppConstants() {
        // Prevent instantiation of utility/constants class
    }
}
