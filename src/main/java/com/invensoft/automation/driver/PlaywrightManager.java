package com.invensoft.automation.driver;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

import java.util.List;

/**
 * Owns the Playwright objects for the current thread: one Playwright, Browser, BrowserContext and Page per thread.
 * Every method is static but the state lives in a ThreadLocal, so parallel threads never see each other's browser.
 */
public final class PlaywrightManager {

    private static final ThreadLocal<Session> SESSION = new ThreadLocal<>();

    private PlaywrightManager() {
    }

    /** Starts a fresh, isolated browser session on the current thread and returns its page. */
    public static Page start(BrowserName browserName, boolean headless) {
        if (SESSION.get() != null) {
            throw new IllegalStateException("A Playwright session is already running on this thread. Call stop() first.");
        }
        Playwright playwright = Playwright.create();
        Browser browser = null;
        BrowserContext context = null;
        try {
            browser = launch(playwright, browserName, headless);
            context = browser.newContext(contextOptions(headless));
            Page page = context.newPage();
            SESSION.set(new Session(playwright, browser, context, page));
            return page;
        } catch (RuntimeException e) {
            closeQuietly(context);
            closeQuietly(browser);
            closeQuietly(playwright);
            throw e;
        }
    }

    public static Page page() {
        return current().page();
    }

    public static BrowserContext context() {
        return current().context();
    }

    public static Browser browser() {
        return current().browser();
    }

    public static Playwright playwright() {
        return current().playwright();
    }

    public static boolean isActive() {
        return SESSION.get() != null;
    }

    /** Full-page PNG of the current page, or null when there is no live page (never throws). */
    public static byte[] screenshot() {
        Session session = SESSION.get();
        if (session == null) {
            return null;
        }
        try {
            return session.page().screenshot(new Page.ScreenshotOptions().setFullPage(true));
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Closes context, browser and Playwright in that order. Safe to call twice or with no session. */
    public static void stop() {
        Session session = SESSION.get();
        if (session == null) {
            return;
        }
        try {
            closeQuietly(session.context());
            closeQuietly(session.browser());
            closeQuietly(session.playwright());
        } finally {
            SESSION.remove();
        }
    }

    /** Blocks until the user closes the browser window. Does nothing when there is no session. */
    public static void waitUntilBrowserClosed() {
        Session session = SESSION.get();
        if (session == null) {
            return;
        }
        try {
            // waitForCondition keeps Playwright's event loop running; timeout 0 = wait with no limit
            session.page().waitForCondition(
                    () -> !session.browser().isConnected(),
                    new Page.WaitForConditionOptions().setTimeout(0));
        } catch (RuntimeException ignored) {
            // Browser or driver already gone, so there is nothing left to wait for.
        }
    }

    private static Browser launch(Playwright playwright, BrowserName name, boolean headless) {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(headless);
        if (name.isChromiumBased() && !headless) {
            options.setArgs(List.of("--start-maximized"));
        }
        return switch (name) {
            case CHROMIUM -> playwright.chromium().launch(options);
            case CHROME -> playwright.chromium().launch(options.setChannel("chrome"));
            case EDGE -> playwright.chromium().launch(options.setChannel("msedge"));
            case FIREFOX -> playwright.firefox().launch(options);
            case WEBKIT -> playwright.webkit().launch(options);
        };
    }

    /** Headless gets a fixed 1920x1080 viewport; headed uses the real maximized window (no fixed viewport). */
    private static Browser.NewContextOptions contextOptions(boolean headless) {
        Browser.NewContextOptions options = new Browser.NewContextOptions();
        if (headless) {
            options.setViewportSize(1920, 1080);
        } else {
            options.setViewportSize(null);
        }
        return options;
    }

    private static Session current() {
        Session session = SESSION.get();
        if (session == null) {
            throw new IllegalStateException("No Playwright session on this thread. Call PlaywrightManager.start() first.");
        }
        return session;
    }

    private static void closeQuietly(AutoCloseable resource) {
        if (resource == null) {
            return;
        }
        try {
            resource.close();
        } catch (Exception ignored) {
            // Cleanup must never hide the real test failure.
        }
    }

    private record Session(Playwright playwright, Browser browser, BrowserContext context, Page page) {
    }
}
