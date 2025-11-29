package com.demo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration manager that supports base and environment-specific properties.
 * <p>
 * Order of resolution (lowest to highest priority):
 *  - config.properties
 *  - config-{env}.properties (env from system property/env var "env", default "dev")
 */
public final class ConfigManager {

    private static final Logger log = LoggerFactory.getLogger(ConfigManager.class);
    private static final String BASE_CONFIG = "/config.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        log.info("=========================================");
        log.info("AUTOMATION FRAMEWORK INITIALIZATION START");
        log.info("=========================================");
        log.info("Loading base configuration from: {}", BASE_CONFIG);
        load(BASE_CONFIG);

        String env = System.getProperty("env");
        if (env == null || env.isBlank()) {
            env = System.getenv("env");
        }
        if (env == null || env.isBlank()) {
            env = "dev";
            log.info("No environment specified, defaulting to: {}", env);
        } else {
            log.info("Environment detected from system property/env variable: {}", env);
        }
        String envConfig = "/config-" + env.toLowerCase() + ".properties";
        log.info("Loading environment-specific configuration from: {}", envConfig);
        load(envConfig); // silently ignored if not present
        log.info("Configuration loading completed. Total properties loaded: {}", PROPERTIES.size());
    }

    private static void load(String path) {
        try (InputStream is = ConfigManager.class.getResourceAsStream(path)) {
            if (is != null) {
                int beforeSize = PROPERTIES.size();
                PROPERTIES.load(is);
                int afterSize = PROPERTIES.size();
                log.info("Successfully loaded configuration file: {} (added {} properties)", path, (afterSize - beforeSize));
            } else {
                log.warn("Configuration file not found (will be skipped): {}", path);
            }
        } catch (IOException e) {
            log.error("Failed to load configuration from {}: {}", path, e.getMessage(), e);
            throw new RuntimeException("Failed to load configuration from " + path, e);
        }
    }

    private ConfigManager() {
    }

    public static String get(String key) {
        return PROPERTIES.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        return PROPERTIES.getProperty(key, defaultValue);
    }
}

