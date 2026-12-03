@XBS_Login_Functionality @RegressionTesting
Feature: XBS ERP login functionality

  Scenario Outline: Verify XBS ERP login page and successful login

    ## ═════════════ SETUP ═════════════
    Given test data "<TestCaseId>" is loaded
    And open browser

    ## ═════════════ LOGIN PAGE CHECKS ═════════════
    Then the login page title should be "@login.loginPageTitle"
    And the XBS logo should be displayed on the login page
    And the Forgot Password link should be displayed on the login page

    ## ═════════════ LOGIN ═════════════
    When enter the user name as "@login.username"
    When enter the user password as "@login.password"
    And click on the Sign in button

    ## ═════════════ DASHBOARD CHECKS ═════════════
    Then the user should be navigated to the dashboard
    And the dashboard title should be "@login.dashboardTitle"
#    And the dashboard URL should contain "@login.dashboardUrlPart"
    And Logout

    Examples:
      | TestCaseId   | TestCaseDescription (No usage - only to outline each test case) |
      | TC_LOGIN_001 | Login with admin profile in Chrome                              |