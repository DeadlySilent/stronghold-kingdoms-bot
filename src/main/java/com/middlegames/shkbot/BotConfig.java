package com.middlegames.shkbot;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;

import static com.middlegames.shkbot.SHK.LOG;

/**
 * Bot configuration management.
 * Loads settings from config.properties and provides access to them.
 */
public class BotConfig {

    private static final String CONFIG_FILE = "config.properties";
    private static BotConfig instance;
    private final Properties properties;

    private BotConfig() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                LOG.warn("Unable to find config.properties, using defaults");
                setDefaults();
            } else {
                properties.load(input);
            }
        } catch (IOException e) {
            LOG.warn("Error loading config.properties: " + e.getMessage() + ", using defaults");
            setDefaults();
        }
    }

    private void setDefaults() {
        properties.setProperty("shk.window.wait.timeout", "5000");
        properties.setProperty("shk.connection.retry.delay", "5000");
        properties.setProperty("shk.connection.max.retries", "5");
        properties.setProperty("shk.scout.delay", "2000");
        properties.setProperty("shk.operation.retry.delay", "2000");
        properties.setProperty("shk.screen.throw.exception", "false");
        properties.setProperty("shk.log.level", "DEBUG");
        properties.setProperty("shk.strategy.run.timeout", "0");
        properties.setProperty("shk.strategy.stop.timeout", "10000");
    }

    public static synchronized BotConfig getInstance() {
        if (instance == null) {
            instance = new BotConfig();
        }
        return instance;
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            LOG.warn("Invalid integer for " + key + ": " + value + ", using default: " + defaultValue);
            return defaultValue;
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    public long getLong(String key, long defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            LOG.warn("Invalid long for " + key + ": " + value + ", using default: " + defaultValue);
            return defaultValue;
        }
    }

    public float getFloat(String key, float defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            LOG.warn("Invalid float for " + key + ": " + value + ", using default: " + defaultValue);
            return defaultValue;
        }
    }

    public static int getWindowWaitTimeout() {
        return getInstance().getInt("shk.window.wait.timeout", 5000);
    }

    public static int getConnectionRetryDelay() {
        return getInstance().getInt("shk.connection.retry.delay", 5000);
    }

    public static int getConnectionMaxRetries() {
        return getInstance().getInt("shk.connection.max.retries", 5);
    }

    public static int getScoutDelay() {
        return getInstance().getInt("shk.scout.delay", 2000);
    }

    public static int getOperationRetryDelay() {
        return getInstance().getInt("shk.operation.retry.delay", 2000);
    }

    public static boolean getScreenThrowException() {
        return getInstance().getBoolean("shk.screen.throw.exception", false);
    }

    public static String getLogLevel() {
        return getInstance().getProperty("shk.log.level", "DEBUG");
    }

    public static long getStrategyRunTimeout() {
        return getInstance().getLong("shk.strategy.run.timeout", 0);
    }

    public static long getStrategyStopTimeout() {
        return getInstance().getLong("shk.strategy.stop.timeout", 10000);
    }

    public static void applyLogLevel(Logger logger) {
        String level = getLogLevel();
        switch (level) {
            case "TRACE":
                logger.setLevel(Level.TRACE);
                break;
            case "DEBUG":
                logger.setLevel(Level.DEBUG);
                break;
            case "INFO":
                logger.setLevel(Level.INFO);
                break;
            case "WARN":
                logger.setLevel(Level.WARN);
                break;
            case "ERROR":
                logger.setLevel(Level.ERROR);
                break;
            default:
                logger.setLevel(Level.DEBUG);
        }
    }
}