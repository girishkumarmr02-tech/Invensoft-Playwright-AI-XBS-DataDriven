package com.invensoft.automation.hooks;

import com.invensoft.automation.config.ConfigReader;
import com.invensoft.automation.context.ScenarioContext;
import com.invensoft.automation.driver.PlaywrightManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class Hooks {

    private final ScenarioContext context;

    public Hooks(ScenarioContext context) {
        this.context = context;
    }

    /** Runs before every scenario: hands the scenario to the context and records the execution details in the report. */
    @Before
    public void beforeScenario(Scenario scenario) {
        context.setScenario(scenario);
        ConfigReader config = ConfigReader.instance();
        scenario.log("Environment: " + config.getEnvironment()
                + " | Browser: " + config.get("browser", "chrome")
                + " | Headless: " + config.getBoolean("headless", false)
                + " | URL: " + config.get("url", ""));
    }

    /** Runs after every scenario: attaches a screenshot if it failed, then always closes the browser. */
    @After
    public void afterScenario(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                byte[] screenshot = PlaywrightManager.screenshot();
                if (screenshot != null) {
                    scenario.attach(screenshot, "image/png", scenario.getName());
                }
            }
            if (shouldKeepBrowserOpen(scenario)) {
                scenario.log("Browser left open. Close the browser window to continue.");
                PlaywrightManager.waitUntilBrowserClosed();
            }
        } finally {
            PlaywrightManager.stop();   // still cleans up after you close the window
        }
    }

    private boolean shouldKeepBrowserOpen(Scenario scenario) {
        ConfigReader config = ConfigReader.instance();
        if (config.getBoolean("headless", false) || !PlaywrightManager.isActive()) {
            return false;                         // no window to look at
        }
        String mode = config.get("keep.browser.open", "never").trim().toLowerCase();
        return mode.equals("always") || (mode.equals("failure") && scenario.isFailed());
    }
}
