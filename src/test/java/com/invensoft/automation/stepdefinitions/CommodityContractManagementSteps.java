package com.invensoft.automation.stepdefinitions;

import com.invensoft.automation.models.*;
import com.invensoft.automation.config.ConfigReader;
import com.invensoft.automation.context.ScenarioContext;
import com.invensoft.automation.data.TestDataRepository;
import com.invensoft.automation.driver.PlaywrightManager;
import com.invensoft.automation.pages.CommodityContractManagement;
import com.invensoft.automation.utils.PlaywrightCommonWebElements;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.invensoft.automation.utils.PlaywrightCommonWebElements.exactPattern;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Cucumber glue for every step in CommodityContractManagementFlatPrice.feature. */
public class CommodityContractManagementSteps {

    private static final String MODULE = "commodityContractManagementFlatPrice";
    private final ScenarioContext context;
    private CommodityContractManagement page;
    private String createdContractNumber;
    private PlaywrightCommonWebElements pcw;


    public CommodityContractManagementSteps(ScenarioContext context) {
        this.context = context; }

    @Given("CCM test data {string} is loaded")
    public void loadTestData(String testCaseId) {
        CommodityContractTestData testData = TestDataRepository
                .forModule(MODULE, CommodityContractTestData.class)
                .get(testCaseId);
        context.put(MODULE, testData);

        for (String section : List.of("basicDetails", "productDetails", "commissionDetails",
                "deliveryTerms", "validatedeliveryTerms", "documents", "remarks", "contract", "modify",
                "commissionDetailsValidation")) {
            context.put(section, testData.module(section));
        }

        Map<String, String> loginValues = new LinkedHashMap<>(testData.login() == null
                ? Map.of() : testData.login());
        ConfigReader config = ConfigReader.instance();
        loginValues.put("username", config.getRequired("username"));
        loginValues.put("password", config.getRequired("password"));
        context.put("login", new TestDataModule(testCaseId, loginValues));
        context.log("Test case ID: " + testData.testCaseId() + " - " + testData.description());
    }

    private CommodityContractManagement ccm() {
        if (page == null) page = new CommodityContractManagement(PlaywrightManager.page());
        return page;
    }

    private PlaywrightCommonWebElements pcw() {
        if (pcw == null) pcw = new PlaywrightCommonWebElements(PlaywrightManager.page());
        return pcw;
    }

    private CommodityContractTestData data(String id) {
        CommodityContractTestData data = context.get(MODULE, CommodityContractTestData.class);
        Assert.assertEquals(data.testCaseId(), id, "Loaded CCM data must match the scenario example");
        return data;
    }

    @When("user navigates to {string} dashboard sidebar menu")
    public void navigateSidebar(String menu) {
        Assert.assertEquals(menu, "Commercial");
        ccm().openCommercial();
    }

    @When("user clicks on {string} section on the dashboard page")
    public void openModule(String module) {
        Assert.assertEquals(module, "Commodity Contract Management");
        ccm().openModule();
    }

    @When("clicks on {string} {string} icon on the Commodity Contract Management dashboard")
    public void createContract(String caption, String icon) {
        Assert.assertEquals(caption, "Create");
        Assert.assertEquals(icon, "create-new");
        ccm().openCreateForm();
    }

    @When("clicks on {string} icon on the {string} dashboard")
    public void clicksOnIconOnTheDashboard(String caption, String dashboard) {
        ccm().openCreateForm();
    }

    @And("verifies that the {string} section is displayed")
    public void verifiesThatTheSectionIsDisplayed(String name) {
        ccm().sectionVisible(name);
    }

    @Then("verify the mandatory validation indicator is displayed for fields {string}")
    public void verifyTheMandatoryValidationIndicatorIsDisplayedForFields(String fields) {
        ccm().verifyRequiredMarkers(Arrays.stream(fields.split(",")).map(String::trim).distinct().toList());
    }

    @And("click on {string} radio button")
    public void clickOnRadioButton(String radio) {
//        Assert.assertEquals(radio, "Mandatory Only");
        ccm().clickMandatoryOnlyRadio();
    }

    @Then("Verify step number {string} section {string} displays the mandatory red badge")
    public void verifyStepNumberSectionDisplaysTheMandatoryRedBadge(String stepNumber, String sectionLabel) {
        pcw().verifyMandatoryBadge(stepNumber, sectionLabel);
    }

    @And("Click on {string} button")
    public void clickOnButton(String buttonName) {
        pcw().clickOnButton(buttonName);
    }

    @Then("Click on {string} toggle button")
    public void clickOnToggleButton(String arg0) {
        pcw().clickOnNavigationToggle();
    }

    @When("user selects {string} from the {string} dropdown in the {string} section")
    public void userSelectsFromTheDropdownInTheSection(String testDataKey, String dropdownName, String sectionName) {
        String optionValue = context.resolve(testDataKey);
        pcw().selectDropdownValue(sectionName, dropdownName, optionValue);
        }

    @When("User selects {string} from the {string} small dropdown in the {string} section")
    public void userSelectsFromSmallDropdown(String testDataKey, String field, String section) {
        String resolvedOption = context.resolve(testDataKey);   // your existing @basicDetails.exchange -> "LONDON - ROBUSTA" resolver
        pcw().selectSmallDropdown(section, field, resolvedOption);

    }
    @When("user enters {string} in {string} text field in the {string} section")
    public void userEntersInTextFieldInTheSection(String testDataKey, String fieldName, String sectionName) {
        String value = context.resolve(testDataKey);
        pcw().enterTextInSectionField(sectionName, fieldName, value);
    }

    @And("Click on {string} and {string} button")
    public void clickOnAndButton(String buttonName, String yesButtonName) {
        Page page = PlaywrightManager.page();

        Locator button;
        if (buttonName.equalsIgnoreCase("Close")) {
            Locator dialog = page.locator(".p-dialog:visible").last();
            button = dialog.getByRole(AriaRole.BUTTON,
                    new Locator.GetByRoleOptions().setName("Close").setExact(true));

            if (button.count() == 0) {
                button = dialog.locator("button").filter(
                        new Locator.FilterOptions().setHasText(exactPattern("Close")));
            }

            if (button.count() == 0) {
                button = page.getByRole(AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Close").setExact(true));
            }
        } else {
            button = page.getByRole(AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName(buttonName).setExact(true));
        }

        Locator visibleButton = button.filter(new Locator.FilterOptions().setVisible(true)).last();
        visibleButton.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(15000));
        visibleButton.click();

        Locator visibleDialog = page.locator(".p-dialog:visible").last();
        visibleDialog.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(15000));

        Locator yesButton = visibleDialog.getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName(yesButtonName).setExact(true));
        if (yesButton.count() == 0) {
            yesButton = visibleDialog.getByRole(AriaRole.BUTTON,
                    new Locator.GetByRoleOptions().setName(yesButtonName).setExact(false));
        }
        if (yesButton.count() == 0) {
            yesButton = visibleDialog.locator("button").filter(
                    new Locator.FilterOptions().setHasText(exactPattern(yesButtonName)));
        }

        Locator visibleYesButton = yesButton.filter(new Locator.FilterOptions().setVisible(true)).last();

        visibleYesButton.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(15000));
        visibleYesButton.click();
    }

    @When("user selects {string} from the {string} small dropdown in the {string} section")
    public void userSelectsFromTheSmallDropdownInTheSection(String testDataKey, String field, String section) {
        String resolvedOption = context.resolve(testDataKey);
        pcw().selectSmallDropdown(section, field, resolvedOption);
    }

    @Then("verify that the {string} field is displayed as {string}")
    public void verifyThatTheFieldIsDisplayedAs(String field, String expected) {
        pcw().verifyDropdownDisplays("Basic Details", field, context.resolve(expected));

    }

    @When("user enters {string} in {string} long text area field in the {string} section")
    public void userEntersInLongTextAreaFieldInTheSection(String testDataKey, String field, String section) {
        pcw().enterTextInLongTextArea(section, field, context.resolve(testDataKey));

    }

    @Given("user fills product details for test case {string}")
    public void userFillsProductDetailsForTestCase(String testCaseId) {
            List<ProductDetail> products = data(testCaseId).productDetails();
            for (int i = 0; i < products.size(); i++) {
                if (i > 0) {
                    ccm().addProduct();
                }
                ccm().fillProduct(products.get(i), i);
            }
        }

    @When("user fills sustainability details for test case {string}")
    public void userFillsSustainabilityDetails(String testCaseId) {
                List<ProductDetail> products = data(testCaseId).productDetails();
        for (int i = 0; i < products.size(); i++) {
            SustainabilityDetail sustainability = products.get(i).sustainability();
            if (sustainability != null) {
                ccm().fillSustainabilityDetails(i, sustainability);
            }
        }
    }

    @Then("verify the sustainability details are saved for test case {string}")
    public void verifySustainabilitySaved(String testCaseId) {
        List<ProductDetail> products = data(testCaseId).productDetails();
        for (int i = 0; i < products.size(); i++) {
            SustainabilityDetail sustainability = products.get(i).sustainability();
            if (sustainability == null) continue;
            ccm().verifySustainabilityChip(i,
                    sustainability.certification() + " · " + format2(sustainability.certificationPremium()));
            ccm().verifySustainabilityChip(i,
                    sustainability.regulation() + " · " + format2(sustainability.regulationPremium()));
            ccm().verifySustainabilityChip(i,
                    sustainability.valueAddition() + " · " + format2(sustainability.valueAdditionPremium()));
        }
    }

    private String format2(String value) {
        if (value == null || value.isBlank()) return "0.00";
        return new java.math.BigDecimal(value)
                .setScale(2, java.math.RoundingMode.HALF_UP)
                .toPlainString();
    }

    @Then("Verify step number {string} section {string} displays the green completed icon")
    public void verifyStepNumberSectionDisplaysTheGreenCompletedIcon(String arg0, String arg1) {
        pcw().verifySectionStepOk(arg0, arg1);
    }

    @Given("user fills multiple commission details for test case {string}")
    public void userFillsMultipleCommissionDetailsForTestCase(String testCaseId) {
        List<CommissionDetail> commissions = data(testCaseId).commissionDetails();
        ccm().fillCommissionDetails(commissions);
    }

    @Then("verify the commission details are saved for test case {string}")
    public void verifyTheCommissionDetailsAreSavedForTestCase(String testCaseId) {
        List<CommissionDetail> commissions = data(testCaseId).commissionDetails();
        for (int i = 0; i < commissions.size(); i++) {
            ccm().verifyCommissionDetail(i, commissions.get(i));
        }
    }
}

//    @And("verifies that the {string} section is displayed")
//    public void sectionIsDisplayed(String section) {
//        Assert.assertTrue(ccm().sectionVisible(section), section + " section should be visible");
//    }
//
//    @When("click on {string} button")
//    public void whenClickFormButton(String name) { clickSaveButton(name); }
//
//    @And("click on {string} button")
//    public void andClickFormButton(String name) { clickSaveButton(name); }
//
//    private void clickSaveButton(String name) {
//        Assert.assertEquals(name, "Save");
//        ccm().save();
//    }
//
//    @Then("verify the mandatory validation indicator is displayed for fields {string}")
//    public void mandatoryIndicators(String fields) {
//        ccm().verifyRequiredMarkers(Arrays.stream(fields.split(",")).map(String::trim).distinct().toList());
//    }
//
//    @Then("Verify step number {string} section {string} displays the mandatory red badge")
//    public void mandatoryBadge(String number, String section) { ccm().verifyStepState(number, section, false); }
//
//    @Then("Verify step number {string} section {string} displays the green completed icon")
//    public void completedBadge(String number, String section) { ccm().verifyStepState(number, section, true); }
//
//    @When("user selects {string} from the {string} dropdown in the {string} section")
//    public void regularDropdown(String value, String field, String section) { selectDropdown(value, field, section); }
//
//    @When("user selects {string} from the {string} literal dropdown in the {string} section")
//    public void literalDropdown(String value, String field, String section) { selectDropdown(value, field, section); }
//
//    @When("user selects {string} from the {string} stale dropdown in the {string} section")
//    public void staleDropdown(String value, String field, String section) {
//        selectDropdown(value, field, section); }
//
//    @When("user selects {string} from the {string} modified dropdown in the {string} section")
//    public void modifiedDropdown(String value, String field, String section) { selectDropdown(value, field, section); }
//
//    private void selectDropdown(String value, String field, String section) {
//        ccm().section(section).waitFor();
//        ccm().select(field, context.resolve(value));
//    }
//
//    @Then("verify that the {string} field is automatically populated based on the logged-in {string}")
//    public void verifyAutoField(String field, String expected) {
//        Assert.assertEquals(ccm().fieldValue(field), context.resolve(expected), field + " should be populated from the active user");
//    }
//
//    @Then("verify that the {string} field is displayed as {string}")
//    public void verifyFieldValue(String field, String expected) {
//        Assert.assertEquals(ccm().fieldValue(field), context.resolve(expected), field + " value mismatch");
//    }
//
//    @When("user enters {string} in {string} text field in the {string} section")
//    public void fillShortField(String value, String field, String section) { fillField(value, field, section); }
//
//    @When("user enters {string} in {string} long text area field in the {string} section")
//    public void fillLongField(String value, String field, String section) { fillField(value, field, section); }
//
//    private void fillField(String value, String field, String section) {
//        ccm().section(section).waitFor();
//        ccm().fillField(field, context.resolve(value));
//    }
//
//    @When("user selects {string} verify {string} value is displayed")
//    public void selectCommissionTypeAndVerifyCurrency(String type, String currency) {
//        CommodityContractTestData data = context.get(MODULE, CommodityContractTestData.class);
//        ccm().ensureCommissionRow(data.commissionDetailsValidation().get("agentBroker"),
//                data.commissionDetailsValidation().get("refNo"));
//        ccm().select("Type", context.resolve(type));
//        ccm().verifyText(context.resolve(currency));
//    }
//
//    @Given("user fills multiple product details for test case {string}")
//    public void fillProductDetails(String testCaseId) {
//        List<ProductDetail> products = data(testCaseId).productDetails();
//        for (int i = 0; i < products.size(); i++) {
//            if (i > 0) ccm().addProduct();
//            ccm().fillProduct(products.get(i), i);
//        }
//    }
//
//    @Given("user fills multiple commission details for test case {string}")
//    public void fillCommissionDetails(String testCaseId) {
//        List<CommissionDetail> rows = data(testCaseId).commissionDetails();
//        if (rows == null) return;
//        for (int i = 0; i < rows.size(); i++) ccm().fillCommission(rows.get(i), i);
//    }
//
//    @When("the user selects Incoterms {string} one by one and verifies {string} is mandatory")
//    public void verifyIncotermsRequirePlace(String incoterms, String field) {
//        for (String term : incoterms.split(",")) {
//            ccm().select("INCO Terms", term.trim());
//            ccm().verifyRequiredMarkers(List.of(field));
//        }
//    }
//
//    @Then("verify the validation message {string} is displayed")
//    public void validationMessage(String message) { ccm().verifyText(context.resolve(message)); }
//
//    @And("verify the validation message {string} is displayed")
//    public void andValidationMessage(String message) { validationMessage(message); }
//
//    @When("the user selects the checkboxes listed in test data {string} under {string}")
//    public void checkDocuments(String listName, String section) {
//        CommodityContractTestData testData = context.get(MODULE, CommodityContractTestData.class);
//        ccm().section(section).waitFor();
//        ccm().selectDocumentSetValues(testData.documentNames(listName.substring(listName.lastIndexOf('.') + 1)), true);
//    }
//
//    @When("the user deselects the checkboxes listed in test data {string} under {string}")
//    public void uncheckDocuments(String listName, String section) {
//        CommodityContractTestData testData = context.get(MODULE, CommodityContractTestData.class);
//        ccm().section(section).waitFor();
//        ccm().selectDocumentSetValues(testData.documentNames(listName.substring(listName.lastIndexOf('.') + 1)), false);
//    }
//
//    @And("verify the message {string} is displayed")
//    public void successMessage(String message) { ccm().verifyText(context.resolve(message)); }
//
//    @Then("capture {string} {string}")
//    public void captureContractNumber(String objectType, String field) {
//        Assert.assertEquals(objectType, "CommercialCommodityPO");
//        Assert.assertEquals(field, "Contract No.");
//        createdContractNumber = ccm().firstContractNumber();
//        context.log("Created contract: " + createdContractNumber);
//    }
//
//    @Then("user captures the created contract number")
//    public void createdNumberCaptured() { Assert.assertFalse(createdContractNumber == null || createdContractNumber.isBlank()); }
//
//    @And("verify {string} is in {string} status")
//    public void verifyStatus(String field, String expected) {
//        Assert.assertEquals(field, "Contract No.");
//        Assert.assertTrue(ccm().contractRow(createdContractNumber).getByText(context.resolve(expected),
//                new com.microsoft.playwright.Page.GetByTextOptions().setExact(true)).isVisible(), "Contract status mismatch");
//    }
//
//    @Then("verify the {string} menu items is displayed for {string}")
//    public void verifyRowMenu(String menuItems, String field) {
//        Assert.assertEquals(field, "Contract No.");
//        ccm().verifyMenuItems(createdContractNumber, context.resolve(menuItems));
//    }
//
//    @Then("search for the created {string} by {string}")
//    public void searchCreatedContract(String objectType, String key) {
//        Assert.assertEquals(objectType, "CommercialCommodityPO");
//        Assert.assertEquals(key, "ContractNumber");
//        ccm().searchContract(createdContractNumber);
//    }
//
//    @When("^the user selects the \"([^\"]*)\"\"([^\"]*)\" for the created Purchase Order$")
//    public void selectCreatedPurchaseOrder(String label, String control) {
//        Assert.assertEquals(label, "Purchase");
//        Assert.assertEquals(control, "checkbox");
//        ccm().selectPurchaseOrder(createdContractNumber);
//    }

