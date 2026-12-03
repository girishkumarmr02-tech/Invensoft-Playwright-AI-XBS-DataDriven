package com.invensoft.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

/**
 * XBS login screen. Holds locators and user actions only: no assertions, no test data, no waiting sleeps.
 * Steps assert with web-first assertions on the Locator accessors, for example
 * assertThat(loginPage.forgotPasswordLink()).isVisible().
 */
public class LoginPage {

    private static final double VISIBILITY_TIMEOUT_MS = 5_000;

    private final Page page;
    private final Locator heading;
    private final Locator microsoftSignInButton;
    private final Locator username;
    private final Locator password;
    private final Locator passwordVisibilityToggle;
    private final Locator rememberMe;
    private final Locator forgotPasswordLink;
    private final Locator signInButton;
    private final Locator logo;
    private final Locator profileIcon;
    private final Locator logoutButton;

    public LoginPage(Page page) {
        this.page = page;
        this.heading = page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("Sign in").setExact(true));
        this.microsoftSignInButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Sign in with Microsoft"));
        this.username = page.getByLabel("Work email", new Page.GetByLabelOptions().setExact(true));
        this.password = page.getByLabel("Password", new Page.GetByLabelOptions().setExact(true));
        this.passwordVisibilityToggle = page.locator(".toggle-icon .p-input-icon"); // CSS: the icon span has no role or label; the p-inputicon host has no box of its own
        this.rememberMe = page.getByRole(AriaRole.CHECKBOX,
                new Page.GetByRoleOptions().setName("Remember Me"));
        this.forgotPasswordLink = page.getByRole(AriaRole.LINK,
                new Page.GetByRoleOptions().setName("Forgot Password?").setExact(true));
        this.signInButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Sign in").setExact(true));
        this.logo = page.locator(".logo-container img"); // CSS: the logo image has no alt text
        this.profileIcon = page.getByLabel("Profile");
        this.logoutButton = page.locator("i.bi-box-arrow-right");
    }

    // ---------- locators for web-first assertions in step definitions ----------

    public Locator heading() {
        return heading;
    }

    public Locator microsoftSignInButton() {
        return microsoftSignInButton;
    }

    public Locator usernameField() {
        return username;
    }

    public Locator passwordField() {
        return password;
    }

    public Locator passwordVisibilityToggle() {
        return passwordVisibilityToggle;
    }

    public Locator rememberMeCheckbox() {
        return rememberMe;
    }

    public Locator forgotPasswordLink() {
        return forgotPasswordLink;
    }

    public Locator signInButton() {
        return signInButton;
    }

    public Locator logo() {
        return logo;
    }

    // ---------- actions ----------

    public void enterUsername(String username) {
        this.username.fill(username);
    }

    public void enterPassword(String password) {
        this.password.fill(password);
    }

    public void clickSignInButton() {
        this.signInButton.click();
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickSignInButton();
    }

    public void pressEnterInPasswordField() {
        this.password.press("Enter");
    }

    public void checkRememberMe() {
        this.rememberMe.check();
    }

    public void clickForgotPassword() {
        this.forgotPasswordLink.click();
    }

    // ---------- existing methods kept so current callers keep compiling ----------

    /** Waits up to 5 seconds for the logo, instead of the old instant isVisible() check. */
    public boolean islogoVisible() {
        return becomesVisible(this.logo);
    }

    public boolean isForgotPasswordLinkVisible() {
        return becomesVisible(this.forgotPasswordLink);
    }

    public String getLoginPageTitle() {
        return this.page.title();
    }

    public String getDashboardTitle() {
        return this.page.title();
    }

    public String getDashboardPageURL() {
        return this.page.url();
    }

    private boolean becomesVisible(Locator locator) {
        try {
            locator.waitFor(new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.VISIBLE)
                    .setTimeout(VISIBILITY_TIMEOUT_MS));
            return true;
        } catch (PlaywrightException e) {
            return false;
        }
    }

    public  void clickLogoutButton() {
        this.profileIcon.click();
        this.logoutButton.click();
    }
}
