@CCM_Create_basicDetails_Product @RegressionTesting
Feature: Commodity contract management

Scenario Outline: Create commodity contract - mandatory validation, Basic Details and Product Details

    ## ═════════════════════════════════════════════════════════════════════════
    ## 🔐  SETUP & LOGIN
    ## ═════════════════════════════════════════════════════════════════════════
    Given test data "<TestCaseId>" is loaded
    And open browser
    When enter the user name as "@login.username"
    When enter the user password as "@login.password"
    Then the user should be navigated to the dashboard

Examples:
| TestCaseId | TestCaseDescription (No usage - only to outline each test case)  |
| TC_CCM_001 | Basic Details and one product, Chrome, admin profile              |
