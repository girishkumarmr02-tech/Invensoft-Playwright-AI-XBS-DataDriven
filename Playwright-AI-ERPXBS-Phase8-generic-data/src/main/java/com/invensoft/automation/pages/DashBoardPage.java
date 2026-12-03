package com.invensoft.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;


public class DashBoardPage {

    private final Page page;
    private final Locator username;
    private final Locator password;
    private final Locator signInButton;

    public DashBoardPage(Page page) {
        this.page = page;
        this.username = page.locator("#username");
        this.password = page.getByPlaceholder("Enter your password");
        this.signInButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Sign in").setExact(true)).last();
    }

    public void enterUsername(String username) {
        this.username.fill(username);
    }

    public void enterPassword(String password) {
        this.password.fill(password);
    }

    public void clickSignInButton() {
        this.signInButton.click();
    }

    public String getDashboardPageURL() {
        return this.page.url();
    }

    public String getDashboardTitle() {
        return this.page.title();
    }
}
