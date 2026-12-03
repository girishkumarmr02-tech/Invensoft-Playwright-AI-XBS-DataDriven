package com.invensoft.automation.factory;

import com.invensoft.automation.config.ConfigReader;
import com.invensoft.automation.driver.BrowserName;
import com.invensoft.automation.driver.PlaywrightManager;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Properties;

/**
 * Compatibility facade. BaseTest and the reporting listener keep calling these methods, while the real
 * browser handling now lives in PlaywrightManager. Configuration is read by ConfigReader.
 */
public class PlaywrightFactory {

    protected Properties prop;

    public static Playwright getPlaywright() {
        return PlaywrightManager.playwright();
    }

    public static BrowserContext getBrowserContext() {
        return PlaywrightManager.context();
    }

    public static Browser getBrowser() {
        return PlaywrightManager.browser();
    }

    /** Returns the current page, or null when no browser is running (the listener relies on that). */
    public static Page getPage() {
        return PlaywrightManager.isActive() ? PlaywrightManager.page() : null;
    }

    public Page initializeBrowser(Properties prop) {
        BrowserName browserName = BrowserName.from(resolve("browser", prop, null));
        boolean headless = Boolean.parseBoolean(resolve("headless", prop, "false"));
        System.out.println("Initializing browser: " + browserName + " (headless=" + headless + ")");

        Page page = PlaywrightManager.start(browserName, headless);
        try {
            page.navigate(prop.getProperty("url"));
        } catch (RuntimeException e) {
            PlaywrightManager.stop();
            throw e;
        }
        return page;
    }

    /** Merged configuration (files, environment variables, -D overrides) as Properties, for existing callers. */
    public Properties init_prop() {
        prop = ConfigReader.instance().asProperties();
        return prop;
    }

    public void close() {
        PlaywrightManager.stop();
    }

    /** Kept for ExtentReportListener: saves a PNG under ./screenshot and returns it as Base64 (null if no page). */
    public static String takeScreenshot() {
        byte[] png = PlaywrightManager.screenshot();
        if (png == null) {
            return null;
        }
        try {
            Path folder = Paths.get(System.getProperty("user.dir"), "screenshot");
            Files.createDirectories(folder);
            Files.write(folder.resolve(System.currentTimeMillis() + ".png"), png);
            return Base64.getEncoder().encodeToString(png);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to create screenshot", e);
        }
    }

    /** -Dkey=value on the Maven command line wins over config.properties, which wins over the default. */
    private static String resolve(String key, Properties prop, String defaultValue) {
        String fromSystem = System.getProperty(key);
        if (fromSystem != null && !fromSystem.isBlank()) {
            return fromSystem;
        }
        return prop.getProperty(key, defaultValue);
    }
}
