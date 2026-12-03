package com.invensoft.automation.context;

import com.invensoft.automation.exceptions.TestDataException;
import com.invensoft.automation.models.TestData;
import io.cucumber.java.Scenario;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Test data for one scenario, one entry per module. PicoContainer creates a fresh instance for every scenario and
 * hands the same instance to every step class and hook, so scenarios (and parallel threads) never share data.
 * Nothing in here is static.
 */
public class ScenarioContext {

    private static final Pattern TOKEN = Pattern.compile("^@([A-Za-z][A-Za-z0-9]*)\\.([A-Za-z][A-Za-z0-9]*)$");

    private final Map<String, TestData> dataByModule = new HashMap<>();
    private Scenario scenario;

    public void setScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    /** Writes a line into this scenario's entry in the report. Does nothing outside a Cucumber run. */
    public void log(String message) {
        if (scenario != null) {
            scenario.log(message);
        }
    }

    public void put(String module, TestData data) {
        dataByModule.put(module, Objects.requireNonNull(data, "test data for module '" + module + "'"));
    }

    public boolean hasModule(String module) {
        return dataByModule.containsKey(module);
    }

    public <T extends TestData> T get(String module, Class<T> type) {
        TestData data = require(module);
        if (!type.isInstance(data)) {
            throw new TestDataException("Test data for module '" + module + "' is a " + data.getClass().getSimpleName()
                    + ", not a " + type.getSimpleName());
        }
        return type.cast(data);
    }

    /**
     * Turns a feature value such as "@login.username" or "@contract.contractNumber" into the real value.
     * The module is found by name, so adding a module needs no change here. Any other text is returned as written.
     */
    public String resolve(String value) {
        if (value == null) {
            return null;
        }
        Matcher matcher = TOKEN.matcher(value);
        if (!matcher.matches()) {
            return value;
        }
        return require(matcher.group(1)).token(matcher.group(2));
    }

    private TestData require(String module) {
        TestData data = dataByModule.get(module);
        if (data == null) {
            throw new TestDataException("No test data loaded for module '" + module + "'. Loaded modules: "
                    + dataByModule.keySet() + ". Run the step: test data \"<TestCaseId>\" is loaded");
        }
        return data;
    }
}
