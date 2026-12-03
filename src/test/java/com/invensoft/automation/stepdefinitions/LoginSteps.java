package com.invensoft.automation.stepdefinitions;

import com.invensoft.automation.base.BaseTest;
import com.invensoft.automation.context.ScenarioContext;
import com.invensoft.automation.data.TestDataRepository;
import com.invensoft.automation.models.LoginTestData;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Steps for Login.feature. Extends BaseTest so browser start-up and page objects are not repeated here:
 * "open browser" simply calls BaseTest.setup(). Browser close and failure screenshots live in Hooks.
 */
public class LoginSteps extends BaseTest {

    private static final String MODULE = "login";

    private final ScenarioContext context;

    public LoginSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("test data {string} is loaded")
    public void testDataIsLoaded(String testCaseId) {
        LoginTestData data = TestDataRepository.forModule(MODULE, LoginTestData.class).get(testCaseId);
        context.put(MODULE, data);
        context.log("Test case ID: " + data.testCaseId() + " - " + data.description());
    }

    @Given("open browser")
    public void openBrowser() {
        setup();
    }

    @Then("the login page title should be {string}")
    public void theLoginPageTitleShouldBe(String expectedTitle) {
        assertThat(page).hasTitle(context.resolve(expectedTitle));
    }

    @Then("the XBS logo should be displayed on the login page")
    public void theXbsLogoShouldBeDisplayedOnTheLoginPage() {
        assertThat(loginPage.logo()).isVisible();
    }

    @Then("the Forgot Password link should be displayed on the login page")
    public void theForgotPasswordLinkShouldBeDisplayedOnTheLoginPage() {
        assertThat(loginPage.forgotPasswordLink()).isVisible();
    }

    @When("enter the user name as {string}")
    public void enterTheUserNameAs(String username) {
        loginPage.enterUsername(context.resolve(username));
    }

    @When("enter the user password as {string}")
    public void enterTheUserPasswordAs(String password) {
        loginPage.enterPassword(context.resolve(password));
    }

    @When("click on the Sign in button")
    public void clickOnTheSignInButton() {
        loginPage.clickSignInButton();
    }

    @Then("the user should be navigated to the dashboard")
    public void theUserShouldBeNavigatedToTheDashboard() {
        assertThat(loginPage.heading()).isHidden();
    }

    @Then("the dashboard title should be {string}")
    public void theDashboardTitleShouldBe(String expectedTitle) {
        assertThat(page).hasTitle(context.resolve(expectedTitle));
    }

    @Then("the dashboard URL should contain {string}")
    public void theDashboardUrlShouldContain(String urlPart) {
        assertThat(page).hasURL(java.util.regex.Pattern.compile(
                ".*" + context.resolve(urlPart).replaceAll("[.*+?^${}()|\\\\[\\\\]\\\\/]", "\\\\\\\\$0") + ".*"));
    }

    @And("Logout")
    public void logout() {
        loginPage.clickLogoutButton();
    }
}