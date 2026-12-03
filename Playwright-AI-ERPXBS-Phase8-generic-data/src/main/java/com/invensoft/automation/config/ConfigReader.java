package com.invensoft.automation.config;

import com.invensoft.automation.exceptions.ConfigurationException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.UnaryOperator;

/**
 * Single entry point for configuration.
 *
 * Files are layered (later wins): config/config.properties, then config/{env}.properties, then the untracked
 * config.local.properties in the project root. On top of the files, a value can be overridden at run time.
 * Lookup order for any key, highest priority first:
 *   1. -Dkey=value (system property)
 *   2. XBS_KEY environment variable, for example XBS_PASSWORD
 *   3. the layered files above
 *
 * The environment is chosen with -Denv=uat or XBS_ENV, and defaults to qa.
 * Instances are immutable after construction, so one shared instance is safe across threads.
 */
public final class ConfigReader {

    private static final String BASE_RESOURCE = "config/config.properties";
    private static final String ENVIRONMENT_RESOURCE = "config/%s.properties";
    private static final String ENV_VAR_PREFIX = "XBS_";
    private static final String DEFAULT_ENVIRONMENT = "qa";
    private static final Path DEFAULT_LOCAL_FILE = Paths.get("config.local.properties");
    private static final List<String> ALWAYS_EXPOSED_KEYS = List.of("username", "password");

    private final UnaryOperator<String> systemProperties;
    private final UnaryOperator<String> environmentVariables;
    private final Properties fileProperties = new Properties();
    private final String environment;

    private static final class Holder {
        private static final ConfigReader INSTANCE =
                new ConfigReader(System::getProperty, System::getenv, DEFAULT_LOCAL_FILE);
    }

    public static ConfigReader instance() {
        return Holder.INSTANCE;
    }

    /** Public so tests can inject fake system properties, environment variables and a local file. */
    public ConfigReader(UnaryOperator<String> systemProperties,
                        UnaryOperator<String> environmentVariables,
                        Path localFile) {
        this.systemProperties = systemProperties;
        this.environmentVariables = environmentVariables;

        loadFromClasspath(BASE_RESOURCE);
        this.environment = find("env").orElse(DEFAULT_ENVIRONMENT).toLowerCase(Locale.ROOT);

        String environmentResource = String.format(ENVIRONMENT_RESOURCE, environment);
        if (classLoader().getResource(environmentResource) == null) {
            throw new ConfigurationException("Unknown environment '" + environment + "': "
                    + environmentResource + " was not found on the classpath");
        }
        loadFromClasspath(environmentResource);
        loadLocalFile(localFile);
    }

    public String getEnvironment() {
        return environment;
    }

    public Optional<String> find(String key) {
        return firstNonBlank(
                systemProperties.apply(key),
                environmentVariables.apply(environmentVariableName(key)),
                fileProperties.getProperty(key));
    }

    public String get(String key, String defaultValue) {
        return find(key).orElse(defaultValue);
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return find(key).map(Boolean::parseBoolean).orElse(defaultValue);
    }

    public String getRequired(String key) {
        return find(key).orElseThrow(() -> new ConfigurationException(
                "Missing required configuration '" + key + "' for environment '" + environment + "'. Provide it as "
                        + "environment variable " + environmentVariableName(key) + ", as -D" + key
                        + "=..., or in config.local.properties"));
    }

    /** Merged view for older code that still expects java.util.Properties. */
    public Properties asProperties() {
        Set<String> keys = new TreeSet<>(fileProperties.stringPropertyNames());
        keys.addAll(ALWAYS_EXPOSED_KEYS);
        Properties merged = new Properties();
        for (String key : keys) {
            find(key).ifPresent(value -> merged.setProperty(key, value));
        }
        merged.setProperty("env", environment);
        return merged;
    }

    private static String environmentVariableName(String key) {
        return ENV_VAR_PREFIX + key.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
    }

    private static Optional<String> firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return Optional.of(value.trim());
            }
        }
        return Optional.empty();
    }

    private static ClassLoader classLoader() {
        return Thread.currentThread().getContextClassLoader();
    }

    private void loadFromClasspath(String resource) {
        InputStream stream = classLoader().getResourceAsStream(resource);
        if (stream == null) {
            throw new ConfigurationException("Configuration file not found on classpath: " + resource);
        }
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            fileProperties.load(reader);
        } catch (IOException e) {
            throw new ConfigurationException("Cannot read configuration file '" + resource + "': " + e.getMessage(), e);
        }
    }

    private void loadLocalFile(Path localFile) {
        if (localFile == null || !Files.isRegularFile(localFile)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(localFile, StandardCharsets.UTF_8)) {
            fileProperties.load(reader);
        } catch (IOException e) {
            throw new ConfigurationException("Cannot read local configuration file '" + localFile + "': " + e.getMessage(), e);
        }
    }
}
