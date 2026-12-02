package com.dyad.saucedemo.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads config.properties from the classpath. Any key can be overridden from the
 * command line, for example -Dbrowser=firefox -Dheadless=true.
 */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = load();

    private ConfigReader() {
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream stream = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (stream == null) {
                throw new IllegalStateException(CONFIG_FILE + " not found on the classpath");
            }
            properties.load(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + CONFIG_FILE, e);
        }
        return properties;
    }

    public static String get(String key) {
        String override = System.getProperty(key);
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing configuration key: " + key);
        }
        return value.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static String baseUrl() {
        return get("base.url");
    }

    public static String browser() {
        return get("browser").toLowerCase();
    }

    public static boolean headless() {
        return getBoolean("headless");
    }

    public static int explicitWaitSeconds() {
        return getInt("explicit.wait.seconds");
    }

    public static int pageLoadTimeoutSeconds() {
        return getInt("page.load.timeout.seconds");
    }

    public static String userName() {
        return get("app.username");
    }

    public static String userPassword() {
        return get("app.password");
    }

    public static String checkoutFirstName() {
        return get("checkout.first.name");
    }

    public static String checkoutLastName() {
        return get("checkout.last.name");
    }

    public static String checkoutPostalCode() {
        return get("checkout.postal.code");
    }

    public static String invoiceOutputDir() {
        return get("invoice.output.dir");
    }
}
