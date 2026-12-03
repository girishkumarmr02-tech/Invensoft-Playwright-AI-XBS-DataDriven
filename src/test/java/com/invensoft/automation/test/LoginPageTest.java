package com.invensoft.automation.test;

import com.invensoft.automation.base.BaseTest;
import com.invensoft.automation.constants.ApplicationConstants;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginPageTest extends BaseTest {

    @Test
    public  void loginTest()
    {
        loginPage.islogoVisible();
        Assert.assertTrue(loginPage.islogoVisible(), "Logo is not visible");
        loginPage.getLoginPageTitle();
        assertThat(page).hasTitle(ApplicationConstants.LOGIN_PAGE_TITLE);
        loginPage.isForgotPasswordLinkVisible();
        Assert.assertTrue(loginPage.isForgotPasswordLinkVisible(), "Forgot password link is not visible");
        loginPage.enterUsername(initProperty("username"));
        loginPage.enterPassword(initProperty("password"));
        loginPage.clickSignInButton();
        String dashboardTitle = loginPage.getDashboardTitle();
        String dashboardURL = loginPage.getDashboardPageURL();
//        Assert.assertEquals(dashboardURL, prop.getProperty("url"), "Dashboard URL does not match");
        Assert.assertEquals(dashboardTitle, ApplicationConstants.DASHBOARD_TITLE, "Dashboard title does not match");
        System.out.println("Dashboard Title: " + dashboardTitle);
        System.out.println("Dashboard URL: " + dashboardURL);
    }
    
}
