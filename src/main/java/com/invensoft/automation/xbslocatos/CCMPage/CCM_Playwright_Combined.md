# CCM Playwright Java Automation – Utility, Page Object and Locator Inventory

Contents: 1) Locator inventory, 2) CCMPage.java, 3) PlaywrightCommonWebElements.java

---

## 1. CCM Locator Inventory


Reliability: **High** = role/real id/own class, **Medium** = depends on a project class or chaining, **Low** = positional or inferred.

| # | Element | Type | Locator (in CCMPage) | Reliability / notes |
|---|---------|------|----------------------|---------------------|
| 1 | Dialog | role=dialog | `getByRole(DIALOG, "Commodity Contract Management - Create")` | High. aria-labelledby points at a generated id but resolves to the title text |
| 2 | Dialog title | span | `dialog.locator(".p-dialog-title")` | High |
| 3 | Dialog close (X) | button aria-label=Close | `dialog.locator(".p-dialog-header button[aria-label='Close']")` | High. Scoped, because the footer also has a "Close" button |
| 4 | Section nav | nav aria-label=Sections | `dialog.getByRole(NAVIGATION, "Sections")` | High |
| 5 | Nav collapse toggle | button.nav-toggle | `sectionNav.locator("button.nav-toggle")` | Medium. No text/name; `aria-expanded` available |
| 6 | Section tab (Basic Details / Product Details / Delivery Terms) | button.nav-item | `sectionButton(label)` filters `.nav-item` by its `.nav-label` | High |
| 7 | Step number | span.step-no | `sectionStepNumber(label)` | High |
| 8 | Mandatory badge | span.step-badge | `sectionBadge(label)` (count shown, e.g. 11) | High. Red colour is CSS, not in HTML |
| 9 | Error state | class `has-error` on nav-item | `verifyHasClass(sectionButton, "has-error")` | Medium (app class) |
| 10 | Mandatory Only | button role=switch | `getByRole(SWITCH, "Mandatory Only")` | High. `aria-checked` |
| 11 | Trade type Purchase/Sales | div role=radio | `tradeType(name)` | High. Purchase is `p-disabled` in the sample |
| 12 | Text inputs (Contract No., Amend No., CP Ref. 1/2, Place, POL/POD Description, ...) | input | `textInput(label)` = input-text host -> filter by label -> input | Medium. Labels are not linked (`for="float-label"`), so getByLabel fails |
| 13 | Contract Date | p-calendar input | `#contract_date` (real id) | High |
| 14 | Other date inputs (Amend Date, cost Date) | p-calendar input | `dateInput(label)`; cost date via `costCell(row,"Date")` | Medium. `birth_date` ids are copy-pasted, do not use |
| 15 | Dropdowns (Class, Pricing, Billing Location, Shipping Location, Counterparty, Shipper, Exchange, Fixation By, Fixation Terms, Invoice Currency, Price Currency / UOM, Season, Payment Terms, Tax Structure, With Holding Tax Structure, Trader, INCO Terms, Basis of Sale, Port of Loading/Discharge, Final Destination, Weight Terms, Country of Origin, Arbitration) | span role=combobox | `dropdown(label)` through floating label | Medium-High. Not by aria-label: PrimeNG changes it after a selection |
| 16 | Dropdown options | role=option in body overlay (`xdd-panel`) | `ui.dropdownOption(text)` | **Unverified**: panel markup was not in the HTML |
| 17 | "+" add-master icon | i.pi-plus-circle | `addMasterIconFor(dropdownLabel)` | Medium. Many are `is-hidden`; innermost formgrid used |
| 18 | Text areas (Payment Terms Description, Terms and Conditions, Remarks, Instructions, Internal Remarks) | textarea | `textArea(label)` | Medium |
| 19 | With-holding tax switch | button.wht-switch role=switch | `.wht-row button.wht-switch` | Medium. Disabled in sample; text Inclusive may change |
| 20 | Mandatory asterisk | span.mandatory | `mandatoryMarker(label)` | High |
| 21 | Product table rows | tr.pd-row / tr.pd-detail | `productRows`, `productDetailRows` (row i pairs with detail i) | Medium |
| 22 | Product cells (Product, Units, Packing, Qty., UOM, No. of Lots, Price) | td | `productCell(row, column)`, resolved from visible header text | Medium. Header-driven, no width classes |
| 23 | Product dropdown / number inputs | combobox / spinbutton | `productDropdown`, `productNumberInput` | Medium. The product dropdowns have **no aria-label** |
| 24 | Row delete | button.row-del | `productDeleteButton(row)` | Medium. Disabled in sample |
| 25 | Details expand/collapse | button.pd-tg | `productDetailsToggle(row)` (`aria-expanded`, title) | High |
| 26 | Detail fields (Target Type, Target Date Range, Trade Month, Position Month, Quality, Sustainability) | div.pd-f | `productDetailField(row, label)` | Medium |
| 27 | Validation text | div.text-error | `validationMessage(text)` | High |
| 28 | Sustainability certificates | span.sc-none, i.edit-pointer | not wrapped; chain from `productDetailField(row,"Sustainability Details")` | Medium |
| 29 | Add Product | button | `getByRole(BUTTON, "Add Product")` | High |
| 30 | Product footer counts | span.xt-foot-figs | `[data-section=products] .xt-tbl-foot` | Medium |
| 31 | Cost details table | table.even in `[formarrayname=cost_details]` | `costCell(row, column)` | Medium. Whole block is `is-hidden` in the sample |
| 32 | Add Agent / Broker, Add Documents, Add Supplementary Terms | button.tbl-add in `[data-section]` | `addAgentBrokerButton` etc. | High |
| 33 | Save / Close (footer) | buttons | `footer.getByRole(BUTTON, "Save" / "Close")` | High |
| 34 | Save Draft | button | `getByRole(BUTTON, "Save Draft")` | High |
| 35 | Auto-save | button role=switch | `getByRole(SWITCH, "Auto-save")` | High |
| 36 | XBS Rules | button aria-label "N XBS Rules" | name regex `XBS Rules$` | High (count is dynamic) |
| 37 | Progress | progress + text "2 / 24 *" | `progress.progress-bar`, `.form-progress > span` | High |
| 38 | Draft info | i role=img | `footer.locator("i.draft-info")` | Medium. Tooltip text is in aria-label |

### Ambiguities to know about
- "Shipper Address" appears twice, and "Price Curr" / "Price UOM" appear in the header form and in the product row. These are all hidden (`is-hidden`) inputs, so `textInput(label)` returns more than one match. Scope them yourself before use.
- "Class" `+` icons, address inputs and cost details are all inside `is-hidden` containers in this snapshot, so they are not interactable until the app shows them.

### Not in the supplied HTML (cannot be located without more DOM)
- Dropdown overlay panel and option markup (filter box, empty message).
- Calendar popup (month/year header, day cells).
- The XBS Rules overlay panel and rows.
- Confirm dialog and toast content (`p-toast` and `p-confirmdialog` are empty).
- Contents of the Agent/Broker, Documents, Supplementary Terms tables once added.
- The Mandatory Only red colour: provide the colour if you want `toHaveCSS`.

---

## 2. pages/CCMPage.java

```java
package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import utilities.PlaywrightCommonWebElements;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Page object for the "Commodity Contract Management - Create" dialog.
 * All locators are derived from the supplied outerHTML. Nothing here uses Angular _ngcontent/_nghost
 * attributes, generated ids (pn_id_*, ng-tns-*) or absolute XPath.
 *
 * Key DOM facts this class is built on:
 *  - Fields use PrimeNG floating labels: <label for="float-label"> is NOT linked to the input, so
 *    getByLabel() cannot work. Fields are located as  component-host (xbs-dcloud-*) -> filter by its label text -> control.
 *  - p-dropdown's aria-label equals the placeholder/label only while empty (PrimeNG re-labels it after a
 *    selection), so dropdowns are located through the floating label, not through aria-label.
 *  - Dropdown panels are appended to body (appendTo="body"), so options are searched on the page.
 */
public class CCMPage {

    private final PlaywrightCommonWebElements ui;
    private final Page page;

    // ---- dialog / chrome ----
    private final Locator dialog;
    private final Locator dialogTitle;
    private final Locator dialogCloseIcon;

    // ---- section navigation ----
    private final Locator sectionNav;
    private final Locator sectionNavToggle;

    // ---- toggles / switches ----
    private final Locator mandatoryOnlySwitch;
    private final Locator withholdingTaxSwitch;
    private final Locator autoSaveSwitch;

    // ---- footer ----
    private final Locator footer;
    private final Locator saveButton;
    private final Locator closeButton;
    private final Locator saveDraftButton;
    private final Locator draftInfoIcon;
    private final Locator rulesButton;
    private final Locator formProgressBar;
    private final Locator formProgressText;

    // ---- product details table ----
    private final Locator productTable;
    private final Locator productHeaderCells;
    private final Locator productRows;
    private final Locator productDetailRows;
    private final Locator addProductButton;
    private final Locator productFooter;

    // ---- cost details table (hidden in the supplied DOM: wrapper has class is-hidden) ----
    private final Locator costDetailsWrapper;
    private final Locator costRows;

    // ---- optional tiles ----
    private final Locator addAgentBrokerButton;
    private final Locator addDocumentsButton;
    private final Locator addSupplementaryTermsButton;

    public CCMPage(Page page) {
        this.page = page;
        this.ui = new PlaywrightCommonWebElements(page);

        dialog = ui.getByRole(AriaRole.DIALOG, "Commodity Contract Management - Create");
        dialogTitle = dialog.locator(".p-dialog-title");
        dialogCloseIcon = dialog.locator(".p-dialog-header button[aria-label='Close']");

        sectionNav = dialog.getByRole(AriaRole.NAVIGATION, new Locator.GetByRoleOptions().setName("Sections"));
        sectionNavToggle = sectionNav.locator("button.nav-toggle");

        mandatoryOnlySwitch = dialog.getByRole(AriaRole.SWITCH, new Locator.GetByRoleOptions().setName("Mandatory Only"));
        // text of this switch changes (Inclusive/Exclusive), so it is anchored on its class inside the row
        withholdingTaxSwitch = dialog.locator(".wht-row button.wht-switch[role='switch']");
        autoSaveSwitch = dialog.getByRole(AriaRole.SWITCH, new Locator.GetByRoleOptions().setName("Auto-save"));

        footer = dialog.locator(".form-footer");
        saveButton = footer.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Save").setExact(true));
        closeButton = footer.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Close").setExact(true));
        saveDraftButton = footer.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Save Draft"));
        draftInfoIcon = footer.locator("i.draft-info");
        // aria-label carries a dynamic count ("2 XBS Rules")
        rulesButton = footer.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(Pattern.compile("XBS Rules$")));
        formProgressBar = footer.locator("progress.progress-bar");
        formProgressText = footer.locator(".form-progress > span");

        productTable = dialog.locator("[data-section='products'] table.pd-tbl");
        productHeaderCells = productTable.locator("thead th:not(.is-hidden)");
        productRows = productTable.locator("tbody tr.pd-row");
        productDetailRows = productTable.locator("tbody tr.pd-detail");
        addProductButton = dialog.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Add Product"));
        productFooter = dialog.locator("[data-section='products'] .xt-tbl-foot");

        costDetailsWrapper = dialog.locator("[formarrayname='cost_details']");
        costRows = costDetailsWrapper.locator("table tbody tr");

        addAgentBrokerButton = dialog.locator("[data-section='commission'] button.tbl-add");
        addDocumentsButton = dialog.locator("[data-section='docs'] button.tbl-add");
        addSupplementaryTermsButton = dialog.locator("[data-section='supp'] button.tbl-add");
    }

    // =====================================================================
    // Dynamic locator builders
    // =====================================================================

    /** Matches a floating label whole-text, tolerating the trailing " *" mandatory marker. */
    private static Pattern labelPattern(String label) {
        return Pattern.compile("^\\s*" + Pattern.quote(label) + "\\s*\\*?\\s*$");
    }

    private Locator labelOf(String label) {
        return dialog.locator("label").filter(new Locator.FilterOptions().setHasText(labelPattern(label)));
    }

    private Locator host(String component, String label) {
        return ui.filterHas(dialog.locator(component), labelOf(label));
    }

    /** Text input (xbs-dcloud-input-text). Labels that repeat (e.g. "Shipper Address", "Price Curr") match more than one host. */
    public Locator textInput(String label) {
        return host("xbs-dcloud-input-text", label).locator("input");
    }

    public Locator textArea(String label) {
        return host("xbs-dcloud-input-textarea", label).locator("textarea");
    }

    public Locator dateInput(String label) {
        return host("xbs-dcloud-input-calendar", label).locator("p-calendar input");
    }

    /** Clickable combobox of a floating-label dropdown. */
    public Locator dropdown(String label) {
        return host("xbs-dcloud-dropdown", label).locator("[role='combobox']");
    }

    /** Mandatory asterisk element of a field label. */
    public Locator mandatoryMarker(String label) {
        return labelOf(label).locator("span.mandatory");
    }

    /** "+" icon next to a dropdown (add master record). Innermost formgrid containing the dropdown. */
    public Locator addMasterIconFor(String dropdownLabel) {
        return dialog.locator("div.formgrid.grid")
                .filter(new Locator.FilterOptions().setHas(host("xbs-dcloud-dropdown", dropdownLabel)))
                .last().locator("i.pi-plus-circle:not(.is-hidden)");
    }

    /** Trade type select-button (Purchase / Sales) - exposed as role=radio. */
    public Locator tradeType(String name) {
        return dialog.getByRole(AriaRole.RADIO, new Locator.GetByRoleOptions().setName(name).setExact(true));
    }

    public Locator sectionButton(String sectionLabel) {
        return sectionNav.locator("button.nav-item").filter(new Locator.FilterOptions()
                .setHas(page.locator(".nav-label").filter(new Locator.FilterOptions().setHasText(PlaywrightCommonWebElements.exactPattern(sectionLabel)))));
    }

    public Locator sectionStepNumber(String sectionLabel) {
        return sectionButton(sectionLabel).locator(".step-no");
    }

    public Locator sectionBadge(String sectionLabel) {
        return sectionButton(sectionLabel).locator(".step-badge");
    }

    public Locator sectionCard(String dataSection) {
        return dialog.locator("[data-section='" + dataSection + "']");
    }

    /** Inline validation text, e.g. "Target range is required". */
    public Locator validationMessage(String text) {
        return dialog.locator(".text-error").filter(new Locator.FilterOptions().setHasText(text));
    }

    // ---- product table: header driven, so it survives column reordering ----

    /** Zero-based index of a visible product column (header text minus "*"). */
    private int productColumnIndex(String column) {
        List<String> headers = productHeaderCells.allInnerTexts();
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).replace("*", "").trim().equals(column)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Product column '" + column + "' not found. Available: " + headers);
    }

    public Locator productCell(int rowIndex, String column) {
        return productRows.nth(rowIndex).locator("td:not(.is-hidden)").nth(productColumnIndex(column));
    }

    public Locator productDropdown(int rowIndex, String column) {
        return productCell(rowIndex, column).locator("[role='combobox']");
    }

    public Locator productNumberInput(int rowIndex, String column) {
        return productCell(rowIndex, column).locator("input[role='spinbutton']");
    }

    public Locator productDeleteButton(int rowIndex) {
        return productRows.nth(rowIndex).locator("button.row-del");
    }

    public Locator productDetailsToggle(int rowIndex) {
        return productRows.nth(rowIndex).locator("button.pd-tg");
    }

    /** Field of the expandable detail row (Target Type, Target Date Range, Trade Month, Position Month, Quality, ...). */
    public Locator productDetailField(int rowIndex, String label) {
        return productDetailRows.nth(rowIndex).locator(".pd-f")
                .filter(new Locator.FilterOptions().setHas(
                        page.locator(".pd-lbl").filter(new Locator.FilterOptions().setHasText(labelPattern(label)))));
    }

    public Locator productDetailDropdown(int rowIndex, String label) {
        return productDetailField(rowIndex, label).locator("[role='combobox']");
    }

    public Locator productDetailDateRange(int rowIndex) {
        return productDetailField(rowIndex, "Target Date Range").locator("p-calendar input");
    }

    public Locator productDetailTextArea(int rowIndex, String label) {
        return productDetailField(rowIndex, label).locator("textarea");
    }

    // ---- cost details ----
    public Locator costCell(int rowIndex, String column) {
        List<String> headers = costDetailsWrapper.locator("thead th").allInnerTexts();
        int idx = -1;
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).trim().equals(column)) {
                idx = i;
            }
        }
        if (idx < 0) {
            throw new IllegalArgumentException("Cost column '" + column + "' not found. Available: " + headers);
        }
        return costRows.nth(rowIndex).locator("td").nth(idx);
    }

    // =====================================================================
    // Business methods
    // =====================================================================

    // ---- dialog ----
    public void verifyDialogOpen() {
        ui.verifyElementVisible(dialog);
        ui.verifyText(dialogTitle, "Commodity Contract Management - Create");
    }

    public void closeDialogUsingHeaderIcon() {
        ui.click(dialogCloseIcon);
    }

    // ---- section navigation ----
    public void navigateToSection(String sectionLabel) {
        ui.click(sectionButton(sectionLabel));
    }

    public void navigateToBasicDetails() {
        navigateToSection("Basic Details");
    }

    public void navigateToProductDetails() {
        navigateToSection("Product Details");
    }

    public void navigateToDeliveryTerms() {
        navigateToSection("Delivery Terms");
    }

    public void toggleSectionNavigation() {
        ui.click(sectionNavToggle);
    }

    public void verifySectionStepNumber(String sectionLabel, String stepNumber) {
        ui.verifyText(sectionStepNumber(sectionLabel), stepNumber);
    }

    /**
     * The nav item carries class has-error and shows a numeric .step-badge (count of pending mandatory fields).
     * The red colour itself is CSS and cannot be confirmed from the supplied HTML.
     */
    public void verifyMandatoryBadge(String stepNumber, String sectionLabel) {
        verifySectionStepNumber(sectionLabel, stepNumber);
        ui.verifyHasClass(sectionButton(sectionLabel), "has-error");
        ui.verifyElementVisible(sectionBadge(sectionLabel));
    }

    public void verifyNoMandatoryBadge(String sectionLabel) {
        ui.verifyNotHasClass(sectionButton(sectionLabel), "has-error");
        ui.verifyCount(sectionBadge(sectionLabel), 0);
    }

    public int getSectionBadgeCount(String sectionLabel) {
        return Integer.parseInt(ui.getText(sectionBadge(sectionLabel)));
    }

    // ---- Mandatory Only switch ----
    public void enableMandatoryOnly() {
        ui.turnSwitchOn(mandatoryOnlySwitch);
    }

    public void disableMandatoryOnly() {
        ui.turnSwitchOff(mandatoryOnlySwitch);
    }

    public void verifyMandatoryOnlyEnabled() {
        ui.verifySwitchOn(mandatoryOnlySwitch);
    }

    public void verifyMandatoryOnlyDisabled() {
        ui.verifySwitchOff(mandatoryOnlySwitch);
    }

    // ---- withholding tax switch ----
    public void verifyWithholdingTaxSwitchDisabled() {
        ui.verifyElementDisabled(withholdingTaxSwitch);
    }

    public void verifyWithholdingTaxSwitchText(String expected) {
        ui.verifyContainsText(withholdingTaxSwitch, expected);
    }

    // ---- trade type ----
    public void selectTradeType(String name) {
        ui.selectRadioButton(tradeType(name));
    }

    public void verifyTradeTypeSelected(String name) {
        if (!ui.isRadioSelected(tradeType(name))) {
            throw new AssertionError("Trade type '" + name + "' is not selected");
        }
    }

    public void verifyTradeTypeDisabled(String name) {
        // PrimeNG marks the active, locked option with p-disabled on the button element
        ui.verifyHasClass(tradeType(name), "p-disabled");
    }

    // ---- generic fields ----
    public void enterText(String label, String value) {
        ui.enterText(textInput(label), value);
    }

    public void enterTextArea(String label, String value) {
        ui.enterText(textArea(label), value);
    }

    public void enterContractDate(String value) {
        // real, stable id in the DOM
        Locator contractDate = dialog.locator("#contract_date");
        ui.enterText(contractDate, value);
        ui.pressKey(contractDate, "Enter");
    }

    public void verifyContractNumberReadOnly() {
        ui.verifyElementEditable(textInput("Contract No."), false);
    }

    public void verifyAmendFieldsDisabled() {
        ui.verifyElementDisabled(textInput("Amend No."));
        ui.verifyElementDisabled(dateInput("Amend Date"));
    }

    public void verifyTextValue(String label, String expected) {
        ui.verifyInputValue(textInput(label), expected);
    }

    public void verifyFieldMandatory(String label) {
        ui.verifyElementVisible(mandatoryMarker(label));
    }

    public void verifyFieldNotMandatory(String label) {
        ui.verifyCount(mandatoryMarker(label), 0);
    }

    // ---- dropdowns ----
    public void selectDropdownValue(String label, String optionText) {
        ui.selectCustomDropdownByText(dropdown(label), optionText);
    }

    public String getDropdownValue(String label) {
        return ui.getDropdownDisplayedText(dropdown(label));
    }

    public List<String> getDropdownOptions(String label) {
        return ui.getDropdownOptions(dropdown(label));
    }

    public void verifyDropdownHasOption(String label, String optionText) {
        ui.verifyDropdownOption(dropdown(label), optionText, true);
    }

    public void clickAddMasterIcon(String dropdownLabel) {
        ui.click(addMasterIconFor(dropdownLabel));
    }

    /** Fills the Basic Details fields that are plain dropdowns/inputs; skip null values. */
    public void enterContractDetails(String contractKind, String className, String pricing, String counterparty) {
        if (contractKind != null) {
            selectTradeType(contractKind);
        }
        if (className != null) {
            selectDropdownValue("Class", className);
        }
        if (pricing != null) {
            selectDropdownValue("Pricing", pricing);
        }
        if (counterparty != null) {
            selectDropdownValue("Counterparty", counterparty);
        }
    }

    // ---- validation ----
    public void verifyValidationMessage(String message) {
        ui.verifyElementVisible(validationMessage(message));
    }

    // ---- products ----
    public void addProduct() {
        int before = productRows.count();
        ui.click(addProductButton);
        ui.verifyCount(productRows, before + 1);
    }

    public int getProductRowCount() {
        return productRows.count();
    }

    public void verifyProductRowCount(int expected) {
        ui.verifyCount(productRows, expected);
    }

    public void selectProduct(int rowIndex, String productName) {
        ui.selectCustomDropdownByText(productDropdown(rowIndex, "Product"), productName);
    }

    public void selectProductDropdown(int rowIndex, String column, String optionText) {
        ui.selectCustomDropdownByText(productDropdown(rowIndex, column), optionText);
    }

    public void enterProductNumber(int rowIndex, String column, String value) {
        ui.enterText(productNumberInput(rowIndex, column), value);
    }

    public void enterProductQuantity(int rowIndex, String qty) {
        enterProductNumber(rowIndex, "Qty.", qty);
    }

    public void enterProductPrice(int rowIndex, String price) {
        enterProductNumber(rowIndex, "Price", price);
    }

    public void deleteProduct(int rowIndex) {
        ui.click(productDeleteButton(rowIndex));
    }

    public void verifyProductDeleteDisabled(int rowIndex) {
        ui.verifyElementDisabled(productDeleteButton(rowIndex));
    }

    public void expandProductDetails(int rowIndex) {
        Locator toggle = productDetailsToggle(rowIndex);
        if ("false".equals(ui.getAttribute(toggle, "aria-expanded"))) {
            ui.click(toggle);
        }
    }

    public void collapseProductDetails(int rowIndex) {
        Locator toggle = productDetailsToggle(rowIndex);
        if ("true".equals(ui.getAttribute(toggle, "aria-expanded"))) {
            ui.click(toggle);
        }
    }

    public void verifyTargetRangeRequired(int rowIndex) {
        ui.verifyElementVisible(productDetailField(rowIndex, "Target Date Range").locator(".text-error")
                .filter(new Locator.FilterOptions().setHasText("Target range is required")));
    }

    public void verifyProductFooterContains(String text) {
        ui.verifyContainsText(productFooter, text);
    }

    // ---- optional tiles ----
    public void clickAddAgentBroker() {
        ui.click(addAgentBrokerButton);
    }

    public void clickAddDocuments() {
        ui.click(addDocumentsButton);
    }

    public void clickAddSupplementaryTerms() {
        ui.click(addSupplementaryTermsButton);
    }

    // ---- footer ----
    public void clickSave() {
        ui.click(saveButton);
    }

    public void clickClose() {
        ui.click(closeButton);
    }

    public void saveDraft() {
        ui.click(saveDraftButton);
    }

    public void enableAutoSave() {
        ui.turnSwitchOn(autoSaveSwitch);
    }

    public void disableAutoSave() {
        ui.turnSwitchOff(autoSaveSwitch);
    }

    public void openRulesPanel() {
        ui.click(rulesButton);
    }

    /** Progress text looks like "2 / 24 *" (filled / total mandatory). */
    public String getFormProgressText() {
        return ui.getText(formProgressText);
    }

    public void verifyFormProgressMax(String max) {
        ui.verifyAttribute(formProgressBar, "max", max);
    }

    // ---- debugging helpers ----
    public void highlight(Locator l) {
        ui.highlightElement(l);
    }

    public byte[] screenshotDialog() {
        return ui.screenshot(dialog);
    }

    public PlaywrightCommonWebElements common() {
        return ui;
    }
}
```

---

## 3. utilities/PlaywrightCommonWebElements.java

```java
package utilities;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Generic, application-independent Playwright helpers.
 *
 * <p>Design rules:
 * <ul>
 *   <li>One instance per {@link Page} (constructor injection) - no static Page/Browser, so it is
 *       safe for parallel Cucumber execution as long as each scenario owns its own Page.</li>
 *   <li>Locator based only (no ElementHandle). Relies on Playwright auto-waiting; no Thread.sleep.</li>
 *   <li>No exception is swallowed; failures carry a message naming the action and the locator.</li>
 * </ul>
 */
public class PlaywrightCommonWebElements {

    private static final double DEFAULT_TIMEOUT_MS = 15_000;
    private static final String HIGHLIGHT_STYLE = "3px solid red";

    private final Page page;
    private final double timeoutMs;

    public PlaywrightCommonWebElements(Page page) {
        this(page, DEFAULT_TIMEOUT_MS);
    }

    public PlaywrightCommonWebElements(Page page, double timeoutMs) {
        this.page = Objects.requireNonNull(page, "page must not be null");
        this.timeoutMs = timeoutMs;
    }

    public Page page() {
        return page;
    }

    // =====================================================================
    // A. LOCATOR STRATEGIES
    // =====================================================================

    /** Role + accessible name (substring, case-insensitive). */
    public Locator getByRole(AriaRole role, String name) {
        return page.getByRole(role, new Page.GetByRoleOptions().setName(name));
    }

    /** Role + accessible name, exact and case-sensitive. */
    public Locator getByRoleExact(AriaRole role, String name) {
        return page.getByRole(role, new Page.GetByRoleOptions().setName(name).setExact(true));
    }

    public Locator getByLabel(String label) {
        return page.getByLabel(label);
    }

    public Locator getByLabel(String label, boolean exact) {
        return page.getByLabel(label, new Page.GetByLabelOptions().setExact(exact));
    }

    public Locator getByPlaceholder(String placeholder) {
        return page.getByPlaceholder(placeholder);
    }

    public Locator getByPlaceholder(String placeholder, boolean exact) {
        return page.getByPlaceholder(placeholder, new Page.GetByPlaceholderOptions().setExact(exact));
    }

    /** exact=true means full-string, case-sensitive match. */
    public Locator getByText(String text, boolean exact) {
        return page.getByText(text, new Page.GetByTextOptions().setExact(exact));
    }

    public Locator getByAltText(String alt) {
        return page.getByAltText(alt);
    }

    public Locator getByTitle(String title) {
        return page.getByTitle(title);
    }

    public Locator getByTestId(String testId) {
        return page.getByTestId(testId);
    }

    public Locator locatorByCSS(String css) {
        return page.locator(css);
    }

    public Locator locatorByXPath(String xpath) {
        return page.locator(xpath.startsWith("xpath=") ? xpath : "xpath=" + xpath);
    }

    public Locator locatorById(String id) {
        return page.locator("[id='" + id.replace("'", "\\'") + "']");
    }

    public Locator locatorByClass(String className) {
        return page.locator("." + className);
    }

    // =====================================================================
    // J. LOCATOR CHAINING
    // =====================================================================

    public Locator filterHasText(Locator parent, String text) {
        return parent.filter(new Locator.FilterOptions().setHasText(text));
    }

    /** Exact, whitespace-tolerant text match (regex anchored). */
    public Locator filterHasExactText(Locator parent, String text) {
        return parent.filter(new Locator.FilterOptions().setHasText(exactPattern(text)));
    }

    public Locator filterHas(Locator parent, Locator inner) {
        return parent.filter(new Locator.FilterOptions().setHas(inner));
    }

    public Locator filterHasNotText(Locator parent, String text) {
        return parent.filter(new Locator.FilterOptions().setHasNotText(text));
    }

    public Locator child(Locator parent, String selector) {
        return parent.locator(selector);
    }

    public Locator childByRole(Locator parent, AriaRole role, String name) {
        return parent.getByRole(role, new Locator.GetByRoleOptions().setName(name));
    }

    public Locator childByText(Locator parent, String text, boolean exact) {
        return parent.getByText(text, new Locator.GetByTextOptions().setExact(exact));
    }

    public Locator first(Locator l) {
        return l.first();
    }

    public Locator last(Locator l) {
        return l.last();
    }

    public Locator nth(Locator l, int index) {
        return l.nth(index);
    }

    /** Regex that matches the whole text of an element, ignoring surrounding whitespace. */
    public static Pattern exactPattern(String text) {
        return Pattern.compile("^\\s*" + Pattern.quote(text) + "\\s*$");
    }

    // =====================================================================
    // B. TEXT FIELDS AND INPUTS
    // =====================================================================

    /** Clears and fills the field (fast, fires input/change). */
    public void enterText(Locator locator, String text) {
        run("enterText", locator, () -> locator.fill(text, new Locator.FillOptions().setTimeout(timeoutMs)));
    }

    public void fillText(Locator locator, String text) {
        enterText(locator, text);
    }

    public void enterTextByPlaceholder(String placeholder, String text) {
        enterText(getByPlaceholder(placeholder), text);
    }

    public void enterTextByLabel(String label, String text) {
        enterText(getByLabel(label), text);
    }

    public void clearText(Locator locator) {
        run("clearText", locator, () -> locator.clear(new Locator.ClearOptions().setTimeout(timeoutMs)));
    }

    /** Types key by key (for masked / autocomplete inputs). delayMs = pause between keys. */
    public void pressSequentially(Locator locator, String text, double delayMs) {
        run("pressSequentially", locator, () -> locator.pressSequentially(text,
                new Locator.PressSequentiallyOptions().setDelay(delayMs).setTimeout(timeoutMs)));
    }

    public void pressSequentially(Locator locator, String text) {
        pressSequentially(locator, text, 0);
    }

    public String getInputValue(Locator locator) {
        return call("getInputValue", locator, () -> locator.inputValue(new Locator.InputValueOptions().setTimeout(timeoutMs)));
    }

    public void verifyInputValue(Locator locator, String expected) {
        assertWith("Input value of " + locator + " should be '" + expected + "'",
                () -> PlaywrightAssertions.assertThat(locator).hasValue(expected, new LocatorAssertions.HasValueOptions().setTimeout(timeoutMs)));
    }

    public void focus(Locator locator) {
        run("focus", locator, () -> locator.focus(new Locator.FocusOptions().setTimeout(timeoutMs)));
    }

    public void blur(Locator locator) {
        run("blur", locator, () -> locator.blur(new Locator.BlurOptions().setTimeout(timeoutMs)));
    }

    /** Presses a key on the element, e.g. "Enter", "Tab", "Control+A". */
    public void pressKey(Locator locator, String key) {
        run("pressKey(" + key + ")", locator, () -> locator.press(key, new Locator.PressOptions().setTimeout(timeoutMs)));
    }

    // =====================================================================
    // C. CLICKABLE ELEMENTS
    // =====================================================================

    public void click(Locator locator) {
        run("click", locator, () -> locator.click(new Locator.ClickOptions().setTimeout(timeoutMs)));
    }

    public void clickByText(String text, boolean exact) {
        click(getByText(text, exact).first());
    }

    public void clickByRole(AriaRole role, String name) {
        click(getByRoleExact(role, name));
    }

    public void clickByPlaceholder(String placeholder) {
        click(getByPlaceholder(placeholder));
    }

    public void doubleClick(Locator locator) {
        run("doubleClick", locator, () -> locator.dblclick(new Locator.DblclickOptions().setTimeout(timeoutMs)));
    }

    public void rightClick(Locator locator) {
        run("rightClick", locator, () -> locator.click(new Locator.ClickOptions()
                .setButton(com.microsoft.playwright.options.MouseButton.RIGHT).setTimeout(timeoutMs)));
    }

    /**
     * Bypasses actionability checks. Use ONLY when an element is genuinely covered/animated by design
     * and the user could still click it (e.g. custom-styled hidden native input). Never a default.
     */
    public void forceClick(Locator locator) {
        run("forceClick", locator, () -> locator.click(new Locator.ClickOptions().setForce(true).setTimeout(timeoutMs)));
    }

    /**
     * Retries a click for legitimate transient failures (re-rendering list, overlay fading out).
     * Each attempt still uses full auto-waiting; the last failure is rethrown with the cause.
     */
    public void clickWithRetry(Locator locator, int attempts) {
        RuntimeException last = null;
        for (int i = 1; i <= attempts; i++) {
            try {
                locator.click(new Locator.ClickOptions().setTimeout(Math.min(timeoutMs, 5_000)));
                return;
            } catch (PlaywrightException e) {
                last = e;
            }
        }
        throw new PlaywrightException("clickWithRetry failed after " + attempts + " attempts on " + locator, last);
    }

    // =====================================================================
    // D. DROPDOWNS
    // =====================================================================

    // ---- native <select> ----
    public void selectByLabel(Locator select, String optionLabel) {
        run("selectByLabel", select, () -> select.selectOption(new SelectOption().setLabel(optionLabel),
                new Locator.SelectOptionOptions().setTimeout(timeoutMs)));
    }

    public void selectByValue(Locator select, String value) {
        run("selectByValue", select, () -> select.selectOption(new SelectOption().setValue(value),
                new Locator.SelectOptionOptions().setTimeout(timeoutMs)));
    }

    public void selectByIndex(Locator select, int index) {
        run("selectByIndex", select, () -> select.selectOption(new SelectOption().setIndex(index),
                new Locator.SelectOptionOptions().setTimeout(timeoutMs)));
    }

    public String getSelectedOption(Locator select) {
        return call("getSelectedOption", select, () -> select.locator("option:checked").innerText());
    }

    public void verifySelectedOption(Locator select, String expectedLabel) {
        assertWith("Selected option of " + select + " should be '" + expectedLabel + "'",
                () -> PlaywrightAssertions.assertThat(select.locator("option:checked"))
                        .hasText(expectedLabel, new LocatorAssertions.HasTextOptions().setTimeout(timeoutMs)));
    }

    // ---- custom (Angular/PrimeNG/React) dropdown: trigger + overlay options (role=option) ----

    /** Opens a custom dropdown and waits until it reports aria-expanded=true. */
    public void openDropdown(Locator trigger) {
        if (!"true".equals(trigger.getAttribute("aria-expanded"))) {
            click(trigger);
        }
        assertWith("Dropdown " + trigger + " should open",
                () -> PlaywrightAssertions.assertThat(trigger)
                        .hasAttribute("aria-expanded", "true", new LocatorAssertions.HasAttributeOptions().setTimeout(timeoutMs)));
    }

    /** Overlay options are usually appended to body, so they are searched on the page, not inside the field. */
    public Locator dropdownOptions() {
        return page.getByRole(AriaRole.OPTION);
    }

    public Locator dropdownOption(String text) {
        return page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(text).setExact(true));
    }

    /** Opens the dropdown, clicks the option whose accessible name equals {@code optionText}. */
    public void selectCustomDropdownByText(Locator trigger, String optionText) {
        openDropdown(trigger);
        Locator option = dropdownOption(optionText);
        assertWith("Option '" + optionText + "' not found in dropdown " + trigger,
                () -> PlaywrightAssertions.assertThat(option.first())
                        .isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(timeoutMs)));
        click(option.first());
        assertWith("Dropdown " + trigger + " should close after selecting '" + optionText + "'",
                () -> PlaywrightAssertions.assertThat(trigger)
                        .hasAttribute("aria-expanded", "false", new LocatorAssertions.HasAttributeOptions().setTimeout(timeoutMs)));
    }

    /** Selects an option inside a known overlay container (use when several overlays can exist). */
    public void selectCustomDropdownOption(Locator trigger, Locator optionsContainer, String optionText) {
        openDropdown(trigger);
        click(optionsContainer.getByRole(AriaRole.OPTION,
                new Locator.GetByRoleOptions().setName(optionText).setExact(true)));
    }

    public void verifyDropdownOption(Locator trigger, String optionText, boolean shouldExist) {
        openDropdown(trigger);
        try {
            LocatorAssertions a = PlaywrightAssertions.assertThat(dropdownOption(optionText));
            if (shouldExist) {
                a.isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(timeoutMs));
            } else {
                a.hasCount(0, new LocatorAssertions.HasCountOptions().setTimeout(timeoutMs));
            }
        } finally {
            page.keyboard().press("Escape");
        }
    }

    public List<String> getDropdownOptions(Locator trigger) {
        openDropdown(trigger);
        try {
            dropdownOptions().first().waitFor(new Locator.WaitForOptions().setTimeout(timeoutMs));
            return dropdownOptions().allInnerTexts();
        } finally {
            page.keyboard().press("Escape");
        }
    }

    /** Text currently shown by the dropdown trigger. */
    public String getDropdownDisplayedText(Locator trigger) {
        return call("getDropdownDisplayedText", trigger, trigger::innerText).trim();
    }

    // =====================================================================
    // E. CHECKBOX, RADIO, SWITCH
    // =====================================================================

    /** Checks only if not already checked. */
    public void check(Locator checkbox) {
        run("check", checkbox, () -> checkbox.check(new Locator.CheckOptions().setTimeout(timeoutMs)));
    }

    public void uncheck(Locator checkbox) {
        run("uncheck", checkbox, () -> checkbox.uncheck(new Locator.UncheckOptions().setTimeout(timeoutMs)));
    }

    public void checkByLabel(String label) {
        check(getByLabel(label));
    }

    public boolean isChecked(Locator checkbox) {
        return call("isChecked", checkbox, checkbox::isChecked);
    }

    public void verifyChecked(Locator checkbox) {
        assertWith(checkbox + " should be checked",
                () -> PlaywrightAssertions.assertThat(checkbox).isChecked(new LocatorAssertions.IsCheckedOptions().setTimeout(timeoutMs)));
    }

    public void verifyUnchecked(Locator checkbox) {
        assertWith(checkbox + " should be unchecked",
                () -> PlaywrightAssertions.assertThat(checkbox)
                        .isChecked(new LocatorAssertions.IsCheckedOptions().setChecked(false).setTimeout(timeoutMs)));
    }

    /** Works for native radios and role=radio widgets (aria-checked). Clicks only if not selected. */
    public void selectRadioButton(Locator radio) {
        if (isRadioSelected(radio)) {
            return;
        }
        click(radio);
        if (!isRadioSelected(radio)) {
            throw new AssertionError("Radio " + radio + " is still not selected after click");
        }
    }

    public boolean isRadioSelected(Locator radio) {
        String aria = radio.getAttribute("aria-checked");
        return aria != null ? "true".equals(aria) : radio.isChecked();
    }

    /** Switch = role=switch with aria-checked (PrimeNG/custom) - falls back to checkbox state. */
    public boolean isSwitchOn(Locator toggle) {
        String aria = toggle.getAttribute("aria-checked");
        return aria != null ? "true".equals(aria) : toggle.isChecked();
    }

    public void toggleSwitch(Locator toggle) {
        boolean before = isSwitchOn(toggle);
        click(toggle);
        assertWith("Switch " + toggle + " should change from " + before + " to " + !before,
                () -> PlaywrightAssertions.assertThat(toggle)
                        .hasAttribute("aria-checked", String.valueOf(!before), new LocatorAssertions.HasAttributeOptions().setTimeout(timeoutMs)));
    }

    public void turnSwitchOn(Locator toggle) {
        if (!isSwitchOn(toggle)) {
            toggleSwitch(toggle);
        }
    }

    public void turnSwitchOff(Locator toggle) {
        if (isSwitchOn(toggle)) {
            toggleSwitch(toggle);
        }
    }

    public void verifySwitchOn(Locator toggle) {
        assertWith("Switch " + toggle + " should be ON",
                () -> PlaywrightAssertions.assertThat(toggle)
                        .hasAttribute("aria-checked", "true", new LocatorAssertions.HasAttributeOptions().setTimeout(timeoutMs)));
    }

    public void verifySwitchOff(Locator toggle) {
        assertWith("Switch " + toggle + " should be OFF",
                () -> PlaywrightAssertions.assertThat(toggle)
                        .hasAttribute("aria-checked", "false", new LocatorAssertions.HasAttributeOptions().setTimeout(timeoutMs)));
    }

    // =====================================================================
    // F. MOUSE AND KEYBOARD
    // =====================================================================

    public void hover(Locator locator) {
        run("hover", locator, () -> locator.hover(new Locator.HoverOptions().setTimeout(timeoutMs)));
    }

    public void dragAndDrop(Locator source, Locator target) {
        run("dragAndDrop", source, () -> source.dragTo(target, new Locator.DragToOptions().setTimeout(timeoutMs)));
    }

    public void scrollIntoView(Locator locator) {
        run("scrollIntoView", locator, () -> locator.scrollIntoViewIfNeeded(
                new Locator.ScrollIntoViewIfNeededOptions().setTimeout(timeoutMs)));
    }

    public void scrollToElement(Locator locator) {
        scrollIntoView(locator);
    }

    /** Wheel-scrolls the page (positive deltaY = down). */
    public void scrollPage(double deltaX, double deltaY) {
        page.mouse().wheel(deltaX, deltaY);
    }

    /** Page-level key press, e.g. "Escape", "Enter". */
    public void press(String key) {
        page.keyboard().press(key);
    }

    /** Keyboard shortcut, e.g. "Control+A", "Control+Shift+K". */
    public void pressShortcut(String shortcut) {
        page.keyboard().press(shortcut);
    }

    // =====================================================================
    // G. WAITS (all locator based, no sleeps)
    // =====================================================================

    public void waitForVisible(Locator l) {
        waitForState(l, WaitForSelectorState.VISIBLE, "visible");
    }

    public void waitForHidden(Locator l) {
        waitForState(l, WaitForSelectorState.HIDDEN, "hidden");
    }

    public void waitForAttached(Locator l) {
        waitForState(l, WaitForSelectorState.ATTACHED, "attached");
    }

    public void waitForDetached(Locator l) {
        waitForState(l, WaitForSelectorState.DETACHED, "detached");
    }

    public void waitForEnabled(Locator l) {
        assertWith(l + " should become enabled",
                () -> PlaywrightAssertions.assertThat(l).isEnabled(new LocatorAssertions.IsEnabledOptions().setTimeout(timeoutMs)));
    }

    public void waitForDisabled(Locator l) {
        assertWith(l + " should become disabled",
                () -> PlaywrightAssertions.assertThat(l).isDisabled(new LocatorAssertions.IsDisabledOptions().setTimeout(timeoutMs)));
    }

    public void waitForEditable(Locator l) {
        assertWith(l + " should become editable",
                () -> PlaywrightAssertions.assertThat(l).isEditable(new LocatorAssertions.IsEditableOptions().setTimeout(timeoutMs)));
    }

    public void waitForURL(String urlGlob) {
        page.waitForURL(urlGlob, new Page.WaitForURLOptions().setTimeout(timeoutMs));
    }

    public void waitForURL(Pattern urlPattern) {
        page.waitForURL(urlPattern, new Page.WaitForURLOptions().setTimeout(timeoutMs));
    }

    private void waitForState(Locator l, WaitForSelectorState state, String label) {
        run("waitFor " + label, l, () -> l.waitFor(new Locator.WaitForOptions().setState(state).setTimeout(timeoutMs)));
    }

    // =====================================================================
    // H. VERIFICATION
    // =====================================================================

    public void verifyElementVisible(Locator l) {
        assertWith(l + " should be visible",
                () -> PlaywrightAssertions.assertThat(l).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(timeoutMs)));
    }

    public void verifyElementHidden(Locator l) {
        assertWith(l + " should be hidden",
                () -> PlaywrightAssertions.assertThat(l).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(timeoutMs)));
    }

    public void verifyElementEnabled(Locator l) {
        assertWith(l + " should be enabled",
                () -> PlaywrightAssertions.assertThat(l).isEnabled(new LocatorAssertions.IsEnabledOptions().setTimeout(timeoutMs)));
    }

    public void verifyElementDisabled(Locator l) {
        assertWith(l + " should be disabled",
                () -> PlaywrightAssertions.assertThat(l).isDisabled(new LocatorAssertions.IsDisabledOptions().setTimeout(timeoutMs)));
    }

    public void verifyElementEditable(Locator l, boolean editable) {
        assertWith(l + " editable should be " + editable,
                () -> PlaywrightAssertions.assertThat(l)
                        .isEditable(new LocatorAssertions.IsEditableOptions().setEditable(editable).setTimeout(timeoutMs)));
    }

    /** Whole-text match (whitespace normalised). */
    public void verifyText(Locator l, String expected) {
        assertWith(l + " text should be '" + expected + "'",
                () -> PlaywrightAssertions.assertThat(l).hasText(expected, new LocatorAssertions.HasTextOptions().setTimeout(timeoutMs)));
    }

    public void verifyContainsText(Locator l, String expectedPart) {
        assertWith(l + " should contain text '" + expectedPart + "'",
                () -> PlaywrightAssertions.assertThat(l).containsText(expectedPart, new LocatorAssertions.ContainsTextOptions().setTimeout(timeoutMs)));
    }

    public void verifyAttribute(Locator l, String name, String expectedValue) {
        assertWith(l + " attribute '" + name + "' should be '" + expectedValue + "'",
                () -> PlaywrightAssertions.assertThat(l)
                        .hasAttribute(name, expectedValue, new LocatorAssertions.HasAttributeOptions().setTimeout(timeoutMs)));
    }

    /** Passes if the element's class list contains {@code cssClass} (e.g. "has-error"). */
    public void verifyHasClass(Locator l, String cssClass) {
        assertWith(l + " should have class '" + cssClass + "'",
                () -> PlaywrightAssertions.assertThat(l).hasClass(
                        Pattern.compile("(^|\\s)" + Pattern.quote(cssClass) + "(\\s|$)"),
                        new LocatorAssertions.HasClassOptions().setTimeout(timeoutMs)));
    }

    public void verifyNotHasClass(Locator l, String cssClass) {
        assertWith(l + " should NOT have class '" + cssClass + "'",
                () -> PlaywrightAssertions.assertThat(l).not().hasClass(
                        Pattern.compile("(^|\\s)" + Pattern.quote(cssClass) + "(\\s|$)"),
                        new LocatorAssertions.HasClassOptions().setTimeout(timeoutMs)));
    }

    public void verifyCount(Locator l, int expected) {
        assertWith(l + " count should be " + expected,
                () -> PlaywrightAssertions.assertThat(l).hasCount(expected, new LocatorAssertions.HasCountOptions().setTimeout(timeoutMs)));
    }

    // =====================================================================
    // I. ELEMENT INFORMATION
    // =====================================================================

    /** Rendered text (innerText) - respects CSS visibility, trimmed. */
    public String getText(Locator l) {
        return call("getText", l, () -> l.innerText(new Locator.InnerTextOptions().setTimeout(timeoutMs))).trim();
    }

    public String getTextContent(Locator l) {
        return call("getTextContent", l, () -> l.textContent(new Locator.TextContentOptions().setTimeout(timeoutMs)));
    }

    /** Returns null when the attribute is absent. */
    public String getAttribute(Locator l, String name) {
        return call("getAttribute(" + name + ")", l, () -> l.getAttribute(name, new Locator.GetAttributeOptions().setTimeout(timeoutMs)));
    }

    public String getElementAttribute(Locator l, String name) {
        return getAttribute(l, name);
    }

    public int getElementCount(Locator l) {
        return l.count();
    }

    public String getElementTagName(Locator l) {
        return call("getElementTagName", l, () -> (String) l.evaluate("e => e.tagName.toLowerCase()"));
    }

    public String getElementClass(Locator l) {
        return getAttribute(l, "class");
    }

    public BoundingBox getBoundingBox(Locator l) {
        return call("getBoundingBox", l, () -> l.boundingBox(new Locator.BoundingBoxOptions().setTimeout(timeoutMs)));
    }

    public boolean isVisible(Locator l) {
        return l.isVisible();
    }

    public boolean isEnabled(Locator l) {
        return l.isEnabled();
    }

    // =====================================================================
    // K. HIGHLIGHT / DEBUG (purely visual; original inline style is restored)
    // =====================================================================

    public void highlightElement(Locator l) {
        run("highlightElement", l, () -> l.first().evaluate(
                "(el, style) => { if (el.dataset.pwOrigOutline === undefined) { el.dataset.pwOrigOutline = el.style.outline; } el.style.outline = style; }",
                HIGHLIGHT_STYLE));
    }

    public void removeHighlight(Locator l) {
        run("removeHighlight", l, () -> l.first().evaluate(
                "el => { if (el.dataset.pwOrigOutline !== undefined) { el.style.outline = el.dataset.pwOrigOutline; delete el.dataset.pwOrigOutline; } }"));
    }

    /**
     * Highlights, then restores after {@code millis}. The wait happens inside Playwright's evaluate
     * promise, so Playwright owns the timer - nothing is left running after the call returns.
     */
    public void highlightElementTemporarily(Locator l, int millis) {
        run("highlightElementTemporarily", l, () -> l.first().evaluate(
                "(el, args) => new Promise(resolve => {"
                        + " const orig = el.style.outline; el.style.outline = args.style;"
                        + " setTimeout(() => { el.style.outline = orig; resolve(); }, args.ms); })",
                java.util.Map.of("style", HIGHLIGHT_STYLE, "ms", millis)));
    }

    /** Highlights every match (e.g. to see why a locator is ambiguous). */
    public void highlightAllMatchingElements(Locator l) {
        l.evaluateAll("(els, style) => els.forEach(el => { if (el.dataset.pwOrigOutline === undefined) { el.dataset.pwOrigOutline = el.style.outline; } el.style.outline = style; })",
                HIGHLIGHT_STYLE);
    }

    public void removeHighlightFromAll(Locator l) {
        l.evaluateAll("els => els.forEach(el => { if (el.dataset.pwOrigOutline !== undefined) { el.style.outline = el.dataset.pwOrigOutline; delete el.dataset.pwOrigOutline; } })");
    }

    public byte[] screenshot(Locator l) {
        return call("screenshot", l, () -> l.screenshot(new Locator.ScreenshotOptions().setTimeout(timeoutMs)));
    }

    public byte[] screenshotPage() {
        return page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
    }

    // =====================================================================
    // L. FRAMES, FILES, DIALOGS
    // =====================================================================

    public FrameLocator getFrameLocator(String frameSelector) {
        return page.frameLocator(frameSelector);
    }

    public void uploadFile(Locator fileInput, Path file) {
        run("uploadFile", fileInput, () -> fileInput.setInputFiles(file, new Locator.SetInputFilesOptions().setTimeout(timeoutMs)));
    }

    public void uploadMultipleFiles(Locator fileInput, Path... files) {
        run("uploadMultipleFiles", fileInput, () -> fileInput.setInputFiles(files, new Locator.SetInputFilesOptions().setTimeout(timeoutMs)));
    }

    /** For a button that opens the OS file chooser instead of exposing an input[type=file]. */
    public void selectFileChooser(Locator trigger, Path... files) {
        FileChooser chooser = page.waitForFileChooser(() -> click(trigger));
        chooser.setFiles(files);
    }

    /** Runs {@code trigger} (which must start the download), saves the file to {@code saveTo}. */
    public Download handleDownload(Runnable trigger, Path saveTo) {
        Download download = page.waitForDownload(trigger);
        download.saveAs(saveTo);
        return download;
    }

    /** Registers a one-shot dialog handler, then runs the action that opens the dialog. */
    public void handleDialog(boolean accept, Runnable action) {
        page.onceDialog(dialog -> {
            if (accept) {
                dialog.accept();
            } else {
                dialog.dismiss();
            }
        });
        action.run();
    }

    // =====================================================================
    // internals
    // =====================================================================

    private void run(String action, Locator l, Runnable r) {
        try {
            r.run();
        } catch (PlaywrightException e) {
            throw new PlaywrightException("Action '" + action + "' failed on " + l + " : " + e.getMessage(), e);
        }
    }

    private <T> T call(String action, Locator l, java.util.function.Supplier<T> s) {
        try {
            return s.get();
        } catch (PlaywrightException e) {
            throw new PlaywrightException("Action '" + action + "' failed on " + l + " : " + e.getMessage(), e);
        }
    }

    private void assertWith(String message, Runnable assertion) {
        try {
            assertion.run();
        } catch (AssertionError e) {
            throw new AssertionError(message + System.lineSeparator() + e.getMessage(), e);
        }
    }
}
```
