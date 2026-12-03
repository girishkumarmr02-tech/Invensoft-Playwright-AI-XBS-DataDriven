package com.invensoft.automation.base;

import com.invensoft.automation.factory.PlaywrightFactory;
import com.invensoft.automation.pages.DashBoardPage;
import com.invensoft.automation.pages.LoginPage;
import com.microsoft.playwright.Page;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.util.Properties;

public class BaseTest {

   protected PlaywrightFactory playwrightFactory;
   protected Page page;
   protected LoginPage loginPage;
   protected DashBoardPage dashBoardPage;
   protected Properties prop;

    @BeforeMethod
    public void setup() {
        playwrightFactory = new PlaywrightFactory();
        prop = playwrightFactory.init_prop();
        page = playwrightFactory.initializeBrowser(prop);
        loginPage = new LoginPage(page);
        dashBoardPage = new DashBoardPage(page);
    }

    @AfterMethod
    public void tearDown() {
        if (playwrightFactory != null) {
            playwrightFactory.close();
        }
    }

    protected String initProperty(String key) {
        if (prop == null) {
            playwrightFactory = new PlaywrightFactory();
            prop = playwrightFactory.init_prop();
        }
        return prop.getProperty(key);
    }
}
