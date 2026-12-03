package com.invensoft.automation.models;

import com.invensoft.automation.config.ConfigReader;

import java.util.ArrayList;
import java.util.List;

/**
 * One login test case. A blank username or password means "use the environment credentials";
 * "<EMPTY>" means a truly empty value; anything else is typed as written. expectedResult is optional:
 * when it is missing, a case with no expectedMessage is treated as a success case.
 */
public record LoginTestData(
        String testCaseId,
        String description,
        String url,
        String browser,
        String loginPageTitle,
        String expectedUrlPart,
        String username,
        String password,
        String expectedTitle,
        String expectedMessage,
        ExpectedResult expectedResult) implements TestData {

    public static final String EMPTY_MARKER = "<EMPTY>";

    public boolean expectsSuccess() {
        if (expectedResult != null) {
            return expectedResult == ExpectedResult.SUCCESS;
        }
        return isBlank(expectedMessage);
    }

    @Override
    public List<String> validate() {
        List<String> problems = new ArrayList<>();
        if (isBlank(description)) {
            problems.add("description is missing or blank");
        }
        if (isBlank(loginPageTitle)) {
            problems.add("loginPageTitle is missing or blank");
        }
        if (isBlank(expectedTitle)) {
            problems.add("expectedTitle is missing or blank");
        }
        if (!isBlank(url) && !url.startsWith("http://") && !url.startsWith("https://")) {
            problems.add("url must start with http:// or https://");
        }
        if (expectsSuccess()) {
            if (isBlank(expectedUrlPart)) {
                problems.add("a success case needs expectedUrlPart");
            }
        } else if (isBlank(expectedMessage)) {
            problems.add("a failure case needs expectedMessage");
        }
        return problems;
    }

    /** The credentials actually typed into the form, with blanks filled from configuration. */
    public LoginCredentials credentials(ConfigReader config) {
        return new LoginCredentials(pick(username, "username", config), pick(password, "password", config));
    }

    /** Adds the secure and aliased tokens on top of the generic field lookup. */
    @Override
    public String token(String field) {
        return switch (field) {
            case "username" -> pick(username, "username", ConfigReader.instance());
            case "password" -> pick(password, "password", ConfigReader.instance());
            case "dashboardTitle" -> expectedTitle;
            case "dashboardUrlPart" -> expectedUrlPart;
            default -> TestData.super.token(field);
        };
    }

    private static String pick(String fromJson, String configKey, ConfigReader config) {
        if (isBlank(fromJson)) {
            return config.getRequired(configKey);
        }
        if (EMPTY_MARKER.equals(fromJson.trim())) {
            return "";
        }
        return fromJson;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
