package com.api.utils;

import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Log4j2
public final class ConfigManager {

    private ConfigManager() {}

    private static final Properties properties = new Properties();
    private static final Map<String, String> envOverrides;
    private static final String activeEnv;

    static {
        envOverrides = loadEnvFile();
        loadConfigProperties();
        activeEnv = Optional.ofNullable(System.getProperty("env"))
                .filter(StringUtils::isNotBlank)
                .orElse(properties.getProperty("active.env"));
        log.info("Loaded config for environment: {}", activeEnv);
    }

    private static Map<String, String> loadEnvFile() {
        Path envPath = Path.of(".env");
        return Optional.of(envPath)
                .filter(Files::exists)
                .map(ConfigManager::parseEnvFile)
                .orElseGet(() -> {
                    log.info("No .env file found, using system env vars / -D properties");
                    return Map.of();
                });
    }

    private static Map<String, String> parseEnvFile(Path envPath) {
        try {
            Map<String, String> secrets = Files.readAllLines(envPath).stream()
                    .map(String::trim)
                    .filter(line -> StringUtils.isNotBlank(line) && !line.startsWith("#") && line.contains("="))
                    .map(line -> line.split("=", 2))
                    .filter(parts -> parts.length == 2 && StringUtils.isNotBlank(parts[1]))
                    .collect(Collectors.toUnmodifiableMap(
                            parts -> parts[0].trim(),
                            parts -> parts[1].trim(),
                            (existing, replacement) -> replacement
                    ));
            log.info("Loaded {} secrets from .env file", secrets.size());
            return secrets;
        } catch (IOException e) {
            log.warn("Failed to read .env file: {}", e.getMessage());
            return Map.of();
        }
    }

    private static void loadConfigProperties() {
        try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties")) {
            properties.load(is);
        } catch (Exception e) {
            log.error("Failed to load config.properties", e);
            throw new IllegalStateException("Config load failed", e);
        }
    }

    public static String getBaseUrl() {
        return properties.getProperty(activeEnv + ".base.url");
    }

    public static String getUserApiBaseUrl() {
        return properties.getProperty(activeEnv + ".user.api.base.url");
    }

    public static String getUserApiKey() {
        return resolveSecret(activeEnv + ".user.api.key", "REQRES_API_KEY");
    }

    public static String getOfferApiBaseUrl() {
        return properties.getProperty(activeEnv + ".offer.api.base.url");
    }

    public static String getCartGraphqlBaseUrl() {
        return properties.getProperty(activeEnv + ".cart.graphql.base.url");
    }

    public static String getApiKey() {
        return properties.getProperty(activeEnv + ".api.key");
    }

    public static String getOAuth2TokenUrl() {
        return resolveSecret(activeEnv + ".oauth2.token.url", "OAUTH2_TOKEN_URL");
    }

    public static String getOAuth2ClientId() {
        return resolveSecret(activeEnv + ".oauth2.client.id", "OAUTH2_CLIENT_ID");
    }

    public static String getOAuth2ClientSecret() {
        return resolveSecret(activeEnv + ".oauth2.client.secret", "OAUTH2_CLIENT_SECRET");
    }

    public static int getConnectionTimeout() {
        return Integer.parseInt(properties.getProperty("connection.timeout", "10"));
    }

    public static int getResponseTimeout() {
        return Integer.parseInt(properties.getProperty("response.timeout", "30"));
    }

    public static int getRetryCount() {
        return Integer.parseInt(properties.getProperty("retry.count", "2"));
    }

    public static String get(String key) {
        return properties.getProperty(key);
    }

    private static String resolveSecret(String propertyKey, String envVarName) {
        String configValue = properties.getProperty(propertyKey, "");
        boolean isPlaceholder = configValue.startsWith("${") && configValue.endsWith("}");

        Optional<String> result = Stream.of(
                        System.getenv(envVarName),
                        envOverrides.get(envVarName),
                        System.getProperty(envVarName),
                        isPlaceholder ? null : configValue
                )
                .filter(StringUtils::isNotBlank)
                .findFirst();

        result.ifPresentOrElse(
                val -> {},
                () -> log.warn("Unresolved secret '{}'. Set env var '{}' or add to .env file", propertyKey, envVarName)
        );
        return result.orElse(null);
    }
}
