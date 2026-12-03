package com.invensoft.automation.data;

import com.invensoft.automation.config.ConfigReader;
import com.invensoft.automation.exceptions.ConfigurationException;
import com.invensoft.automation.exceptions.TestDataException;
import com.invensoft.automation.models.ExpectedResult;
import com.invensoft.automation.models.LoginCredentials;
import com.invensoft.automation.models.LoginTestData;
import org.testng.annotations.Test;

import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

/** Login-specific rules: field validation, credential resolution and token aliases. */
public class LoginTestDataTest {

    private static final Map<String, String> ENV = Map.of("XBS_USERNAME", "qa.user", "XBS_PASSWORD", "s3cret");

    private static ConfigReader config(Map<String, String> environmentVariables) {
        Map<String, String> noSystemProperties = Map.of();
        return new ConfigReader(noSystemProperties::get, environmentVariables::get,
                Paths.get("does-not-exist.properties"));
    }

    private static LoginTestData success() {
        return new LoginTestData("TC_LOGIN_900", "Valid login", "https://example.test/", "chrome",
                "xbs-dcloud", "#/home", "", "", "Dashboard", "", null);
    }

    private static LoginTestData failure() {
        return new LoginTestData("TC_LOGIN_901", "Wrong password", null, null,
                "xbs-dcloud", null, "", "bad", "xbs-dcloud", "Invalid password", ExpectedResult.FAILURE);
    }

    private static LoginTestData withCredentials(String username, String password) {
        return new LoginTestData("TC_LOGIN_910", "credentials test", null, null,
                "xbs-dcloud", "#/home", username, password, "Dashboard", "", null);
    }

    // ---------- validation

    @Test
    public void validSuccessAndFailureRecordsHaveNoProblems() {
        assertTrue(success().validate().isEmpty());
        assertTrue(failure().validate().isEmpty());
    }

    @Test
    public void successRecordIsDerivedFromMissingMessage() {
        assertTrue(success().expectsSuccess());
        assertFalse(failure().expectsSuccess());
    }

    @Test
    public void failureWithoutMessageIsReported() {
        LoginTestData data = new LoginTestData("TC_LOGIN_902", "No message", null, null,
                "xbs-dcloud", null, "", "bad", "xbs-dcloud", "", ExpectedResult.FAILURE);
        List<String> problems = data.validate();
        assertEquals(problems.size(), 1);
        assertTrue(problems.get(0).contains("expectedMessage"), problems.get(0));
    }

    @Test
    public void successWithoutUrlPartIsReported() {
        LoginTestData data = new LoginTestData("TC_LOGIN_903", "No url part", null, null,
                "xbs-dcloud", "", "", "", "Dashboard", "", ExpectedResult.SUCCESS);
        assertTrue(data.validate().get(0).contains("expectedUrlPart"));
    }

    @Test
    public void everyProblemInARecordIsReportedTogether() {
        LoginTestData data = new LoginTestData(" ", "", "ftp://x", null, null, null, "", "", null, "", null);
        assertTrue(data.validate().size() >= 5, data.validate().toString());
    }

    // ---------- credentials

    @Test
    public void blankValuesComeFromConfiguration() {
        LoginCredentials credentials = withCredentials("", "").credentials(config(ENV));
        assertEquals(credentials.username(), "qa.user");
        assertEquals(credentials.password(), "s3cret");
    }

    @Test
    public void explicitJsonValueWinsForThatFieldOnly() {
        LoginCredentials credentials = withCredentials("", "wrong1234").credentials(config(ENV));
        assertEquals(credentials.username(), "qa.user");
        assertEquals(credentials.password(), "wrong1234");
    }

    @Test
    public void emptyMarkerGivesATrulyEmptyValue() {
        LoginCredentials credentials = withCredentials("<EMPTY>", "").credentials(config(ENV));
        assertEquals(credentials.username(), "");
        assertEquals(credentials.password(), "s3cret");
    }

    @Test
    public void missingConfigurationFailsClearly() {
        expectThrows(ConfigurationException.class, () -> withCredentials("", "").credentials(config(Map.of())));
    }

    @Test
    public void toStringNeverShowsThePassword() {
        assertFalse(new LoginCredentials("qa.user", "s3cret").toString().contains("s3cret"));
    }

    // ---------- tokens

    @Test
    public void loginAliasesMapToJsonFields() {
        LoginTestData data = success();
        assertEquals(data.token("dashboardTitle"), "Dashboard");
        assertEquals(data.token("dashboardUrlPart"), "#/home");
    }

    @Test
    public void otherLoginFieldsResolveByTheirOwnName() {
        assertEquals(success().token("loginPageTitle"), "xbs-dcloud");
        assertEquals(failure().token("expectedMessage"), "Invalid password");
    }

    @Test
    public void unknownLoginTokenListsTheFields() {
        TestDataException error = expectThrows(TestDataException.class, () -> success().token("nope"));
        assertTrue(error.getMessage().contains("loginPageTitle"), error.getMessage());
    }
}
