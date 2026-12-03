package com.invensoft.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features/Login.feature",
        glue = {"com.invensoft.automation.stepdefinitions", "com.invensoft.automation.hooks"},
        tags = "",
        plugin = {"pretty",
                "html:target/cucumber-reports/login.html",
                "json:target/cucumber-reports/login.json"})
public class TestRunner extends AbstractTestNGCucumberTests {
}
