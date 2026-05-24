package com.testmu.config;

import org.aeonbits.owner.ConfigCache;

import java.util.Properties;

public class ConfigManager {

    private static final String[] OVERRIDABLE_PROPERTIES = {
        "base.url",
        "api.base.url",
        "browser",
        "headless",
        "implicit.wait",
        "explicit.wait",
        "page.load.timeout",
        "retry.count",
        "screenshot.on.failure",
        "api.timeout",
        "api.key"
    };

    private ConfigManager() {}

    public static FrameworkConfig getConfig() {
        Properties overrideProps = new Properties();
        String env = System.getProperty("env", "default");
        overrideProps.setProperty("env", env);

        String envApiKey = firstNonBlank(
            System.getenv("STAGING_API_KEY"),
            System.getenv("API_KEY"),
            System.getenv("REQRES_API_KEY")
        );
        if (envApiKey != null) {
            overrideProps.setProperty("api.key", envApiKey);
        }

        for (String key : OVERRIDABLE_PROPERTIES) {
            String value = System.getProperty(key);
            if (value != null) {
                overrideProps.setProperty(key, value);
            }
        }

        return ConfigCache.getOrCreate(FrameworkConfig.class, overrideProps);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
