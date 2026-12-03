package com.invensoft.automation.test;

import com.invensoft.automation.base.BaseTest;
import com.invensoft.automation.constants.ApplicationConstants;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class DashBoardTest extends BaseTest {

    @Test
    public void dashboardTitleTest() {
        dashBoardPage.enterUsername(initProperty("username"));
        dashBoardPage.enterPassword(initProperty("password"));
        dashBoardPage.clickSignInButton();
        System.out.println(dashBoardPage.getDashboardTitle());
        assertThat(page).hasTitle(ApplicationConstants.DASHBOARD_TITLE);
    }

}
