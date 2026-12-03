package com.invensoft.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.invensoft.automation.stepdefinitions", "com.invensoft.automation.hooks"},
        tags = "@CCM_Create_basicDetails_Product",
        plugin = {"pretty",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json"})
public class TestRunner extends AbstractTestNGCucumberTests {
}
