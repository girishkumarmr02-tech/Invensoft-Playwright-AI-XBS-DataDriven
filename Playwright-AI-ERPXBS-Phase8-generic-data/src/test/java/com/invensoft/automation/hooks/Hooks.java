package com.invensoft.automation.hooks;

import com.invensoft.automation.driver.PlaywrightManager;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;

public class Hooks {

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
        } finally {
            PlaywrightManager.stop();
        }
    }
}
