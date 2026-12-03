package com.invensoft.automation.context;

import com.invensoft.automation.data.SampleModuleData;
import com.invensoft.automation.data.TestDataRepository;
import com.invensoft.automation.exceptions.TestDataException;
import com.invensoft.automation.models.LoginTestData;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

public class ScenarioContextTest {

    private static SampleModuleData sample(String testCaseId) {
        return TestDataRepository.forModule("sampleModule", SampleModuleData.class).get(testCaseId);
    }

    @Test
    public void genericTokensResolveForAnyModuleWithoutModuleSpecificCode() {
        ScenarioContext context = new ScenarioContext();
        context.put("sampleModule", sample("TC_SAMPLE_001"));
        assertEquals(context.resolve("@sampleModule.referenceNumber"), "REF-1001");
        assertEquals(context.resolve("@sampleModule.quantity"), "5");
    }

    @Test
    public void loginAliasTokensStillWork() {
        ScenarioContext context = new ScenarioContext();
        context.put("login", TestDataRepository.forModule("login", LoginTestData.class).get("TC_LOGIN_001"));
        assertEquals(context.resolve("@login.loginPageTitle"), "xbs-dcloud");
        assertEquals(context.resolve("@login.dashboardTitle"), "Dashboard");
        assertEquals(context.resolve("@login.dashboardUrlPart"), "#/XA1602701");
    }

    @Test
    public void textWithoutATokenIsReturnedAsWritten() {
        ScenarioContext context = new ScenarioContext();
        assertEquals(context.resolve("plain text"), "plain text");
        assertEquals(context.resolve("name@company.com"), "name@company.com");
        assertEquals(context.resolve(null), null);
    }

    @Test
    public void tokenForAModuleThatWasNotLoadedFailsClearly() {
        ScenarioContext context = new ScenarioContext();
        context.put("sampleModule", sample("TC_SAMPLE_001"));
        TestDataException error = expectThrows(TestDataException.class, () -> context.resolve("@contract.contractNumber"));
        assertTrue(error.getMessage().contains("contract"), error.getMessage());
        assertTrue(error.getMessage().contains("sampleModule"), error.getMessage());
    }

    @Test
    public void unknownFieldFailsWithTheAvailableFields() {
        ScenarioContext context = new ScenarioContext();
        context.put("sampleModule", sample("TC_SAMPLE_001"));
        TestDataException error = expectThrows(TestDataException.class, () -> context.resolve("@sampleModule.nope"));
        assertTrue(error.getMessage().contains("referenceNumber"), error.getMessage());
    }

    @Test
    public void typedGetChecksTheModuleType() {
        ScenarioContext context = new ScenarioContext();
        context.put("sampleModule", sample("TC_SAMPLE_001"));
        assertEquals(context.get("sampleModule", SampleModuleData.class).quantity(), 5);
        expectThrows(TestDataException.class, () -> context.get("sampleModule", LoginTestData.class));
    }

    @Test
    public void scenariosDoNotShareData() {
        ScenarioContext first = new ScenarioContext();
        ScenarioContext second = new ScenarioContext();
        first.put("sampleModule", sample("TC_SAMPLE_001"));
        second.put("sampleModule", sample("TC_SAMPLE_002"));
        assertEquals(first.resolve("@sampleModule.referenceNumber"), "REF-1001");
        assertEquals(second.resolve("@sampleModule.referenceNumber"), "REF-1002");

        ScenarioContext untouched = new ScenarioContext();
        expectThrows(TestDataException.class, () -> untouched.resolve("@sampleModule.referenceNumber"));
    }

    @Test
    public void parallelScenariosDoNotSeeEachOthersData() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Future<String>> results = new ArrayList<>();
            for (int i = 0; i < 200; i++) {
                final String id = i % 2 == 0 ? "TC_SAMPLE_001" : "TC_SAMPLE_002";
                final String expected = i % 2 == 0 ? "REF-1001" : "REF-1002";
                Callable<String> scenario = () -> {
                    ScenarioContext context = new ScenarioContext();
                    context.put("sampleModule", sample(id));
                    String actual = context.resolve("@sampleModule.referenceNumber");
                    return actual.equals(expected) ? "ok" : "WRONG: " + actual + " for " + id;
                };
                results.add(pool.submit(scenario));
            }
            for (Future<String> result : results) {
                assertEquals(result.get(), "ok");
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
