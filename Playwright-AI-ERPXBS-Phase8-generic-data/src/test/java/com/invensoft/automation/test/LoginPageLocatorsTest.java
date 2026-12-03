package com.invensoft.automation.test;

import com.invensoft.automation.base.BaseTest;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.assertions.LocatorAssertions;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertTrue;

/** Locator health check: every LoginPage locator must match exactly one visible element. Needs no credentials. */
public class LoginPageLocatorsTest extends BaseTest {

    private static final double TIMEOUT_MS = 3_000;

    @Test
    public void everyLoginLocatorMatchesOneVisibleElement() {
        List<String> problems = new ArrayList<>();
        check("heading", loginPage.heading(), problems);
        check("microsoftSignInButton", loginPage.microsoftSignInButton(), problems);
        check("usernameField", loginPage.usernameField(), problems);
        check("passwordField", loginPage.passwordField(), problems);
        check("passwordVisibilityToggle", loginPage.passwordVisibilityToggle(), problems);
        check("rememberMeCheckbox", loginPage.rememberMeCheckbox(), problems);
        check("forgotPasswordLink", loginPage.forgotPasswordLink(), problems);
        check("signInButton", loginPage.signInButton(), problems);
        check("logo", loginPage.logo(), problems);
        assertTrue(problems.isEmpty(), "Locator problems: " + problems);
    }

    /** Collects every failing locator instead of stopping at the first one. */
    private static void check(String name, Locator locator, List<String> problems) {
        try {
            assertThat(locator).hasCount(1, new LocatorAssertions.HasCountOptions().setTimeout(TIMEOUT_MS));
            assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(TIMEOUT_MS));
        } catch (AssertionError e) {
            String firstLine = String.valueOf(e.getMessage()).split("\\R")[0];
            problems.add(name + " -> " + firstLine);
        }
    }
}
