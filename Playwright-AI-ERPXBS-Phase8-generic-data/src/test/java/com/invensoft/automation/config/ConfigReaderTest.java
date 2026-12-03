package com.invensoft.automation.config;

import com.invensoft.automation.exceptions.ConfigurationException;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Properties;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

public class ConfigReaderTest {

    private static final Path NO_LOCAL_FILE = Paths.get("does-not-exist.properties");

    private static ConfigReader reader(Map<String, String> systemProps, Map<String, String> envVars, Path localFile) {
        return new ConfigReader(systemProps::get, envVars::get, localFile);
    }

    @Test
    public void defaultsToQaEnvironmentAndLoadsItsUrl() {
        ConfigReader config = reader(Map.of(), Map.of(), NO_LOCAL_FILE);
        assertEquals(config.getEnvironment(), "qa");
        assertTrue(config.getRequired("url").startsWith("https://"));
    }

    @Test
    public void systemPropertyBeatsEnvironmentVariable() {
        ConfigReader config = reader(Map.of("browser", "firefox"), Map.of("XBS_BROWSER", "edge"), NO_LOCAL_FILE);
        assertEquals(config.getRequired("browser"), "firefox");
    }

    @Test
    public void environmentVariableBeatsFile() {
        ConfigReader config = reader(Map.of(), Map.of("XBS_BROWSER", "edge"), NO_LOCAL_FILE);
        assertEquals(config.getRequired("browser"), "edge");
    }

    @Test
    public void localFileOverridesCommittedFiles() throws IOException {
        Path local = Files.createTempFile("config-local", ".properties");
        local.toFile().deleteOnExit();
        Files.writeString(local, "browser=webkit\n");
        ConfigReader config = reader(Map.of(), Map.of(), local);
        assertEquals(config.getRequired("browser"), "webkit");
    }

    @Test
    public void missingPasswordFailsWithHelpfulMessage() {
        ConfigReader config = reader(Map.of(), Map.of(), NO_LOCAL_FILE);
        ConfigurationException error = expectThrows(ConfigurationException.class, () -> config.getRequired("password"));
        assertTrue(error.getMessage().contains("XBS_PASSWORD"), error.getMessage());
    }

    @Test
    public void credentialsFromEnvironmentVariablesAreExposedToLegacyProperties() {
        ConfigReader config = reader(Map.of(),
                Map.of("XBS_USERNAME", "qa.user", "XBS_PASSWORD", "s3cret"), NO_LOCAL_FILE);
        Properties merged = config.asProperties();
        assertEquals(merged.getProperty("username"), "qa.user");
        assertEquals(merged.getProperty("password"), "s3cret");
    }

    @Test
    public void unknownEnvironmentFailsFast() {
        ConfigurationException error = expectThrows(ConfigurationException.class,
                () -> reader(Map.of("env", "nope"), Map.of(), NO_LOCAL_FILE));
        assertTrue(error.getMessage().contains("nope"));
        assertFalse(error.getMessage().isBlank());
    }
}
