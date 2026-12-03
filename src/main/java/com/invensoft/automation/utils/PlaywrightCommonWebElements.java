package com.invensoft.automation.utils;

import com.microsoft.playwright.Keyboard;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;


import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class PlaywrightCommonWebElements {

    private final Page page;

    public PlaywrightCommonWebElements(Page page) {
        this.page = Objects.requireNonNull(page, "page must not be null");
    }


    public void highlightElementred(Locator locator) {
        locator.evaluate("""
                element => {
                    element.style.border = '3px solid red';
                    element.style.backgroundColor = '#fff3cd';
                    element.style.boxShadow = '0 0 10px red';
                }
                """);
    }

    public void highlightElementyellow(Locator locator) {
        locator.evaluate("""
                element => {
                    element.style.border = '3px solid yellow';
                    element.style.backgroundColor = '#fff3cd';
                    element.style.boxShadow = '0 0 10px yellow';
                }
                """);
    }

    public void highlightElementgreen(Locator locator) {
        locator.evaluate("""
                element => {
                    element.style.border = '3px solid green';
                    element.style.backgroundColor = '#d4edda';
                    element.style.boxShadow = '0 0 10px green';
                }
                """);
    }

    public void highlightElementshade(Locator locator) {
        locator.evaluate("""
                element => {
                    element.style.border = '3px solid red';
                    element.style.backgroundColor = '#fff3cd';
                    element.style.boxShadow = '0 0 10px yellow';
                }""");
    }

    public void verifySectionStepNumber(String sectionLabel, String stepNumber) {
        verifyText(sectionStepNumber(sectionLabel), stepNumber);
    }

    public void verifyMandatoryBadge(String stepNumber, String sectionLabel) {
        highlightElementred(sectionBadge(sectionLabel));
        verifySectionStepNumber(sectionLabel, stepNumber);
        verifyElementVisible(sectionBadge(sectionLabel));
    }

    public void clickOnNavigationToggle() {
        Locator toggle = page.locator("button.nav-toggle");
        toggle.waitFor(new Locator.WaitForOptions().setTimeout(5000));
        toggle.click();
    }

    public Locator sectionButton(String sectionLabel) {
        return page.locator("button.nav-item").filter(new Locator.FilterOptions()
                .setHas(page.locator(".nav-label").filter(
                        new Locator.FilterOptions().setHasText(exactPattern(sectionLabel)))));
    }

    public Locator sectionStepNumber(String sectionLabel) {
        return sectionButton(sectionLabel).locator(".step-no");
    }

    public Locator sectionBadge(String sectionLabel) {
        return sectionButton(sectionLabel).locator(".step-badge");
    }

    public void verifyText(Locator locator, String expected) {
        assertThat(locator).hasText(
                expected,
                new LocatorAssertions.HasTextOptions().setTimeout(15_000));
    }

    public void verifyElementVisible(Locator locator) {
        assertThat(locator).isVisible(
                new LocatorAssertions.IsVisibleOptions().setTimeout(15_000));
    }

    public void verifyHasClass(Locator locator, String cssClass) {
        assertThat(locator).hasClass(
                Pattern.compile("(^|\\s)" + jsEscape(cssClass) + "(\\s|$)"),
                new LocatorAssertions.HasClassOptions().setTimeout(15_000));
    }

    public void clickOnButton(String buttonName) {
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
        if (visibleButton.count() == 0) {
            throw new IllegalStateException("Button not visible: " + buttonName);
        }

        visibleButton.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(15000));
        visibleButton.click();
    }

    public static Pattern exactPattern(String text) {
        return Pattern.compile("^\\s*" + jsEscape(text) + "\\s*$");
    }

    public static String jsEscape(String text) {
        return text.replaceAll("[.*+?^${}()|\\[\\]\\\\/]", "\\\\$0");
    }

    public void selectCustomDropdownByText(Locator dropdown, String optionText) {
        dropdown.waitFor();
        dropdown.click();
        Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(optionText).setExact(true));
        option.waitFor();
        option.click();
    }

    public String getDropdownDisplayedText(Locator dropdown) {
        return dropdown.innerText().trim();
    }

    public List<String> getDropdownOptions(Locator dropdown) {
        dropdown.click();
        Locator options = page.getByRole(AriaRole.OPTION);
        return options.allInnerTexts();
    }

    public void verifyDropdownOption(Locator dropdown, String optionText, boolean expected) {
        dropdown.click();
        Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(optionText).setExact(true));
        boolean actual = option.isVisible();
        if (actual != expected) {
            throw new AssertionError("Dropdown option validation failed: " + optionText);
        }
    }

    private String normalizeDropdownText(String text) {
        return text == null ? "" : text.trim()
                .replace('\u00A0', ' ')
                .replaceAll("\\s+", " ")
                .replaceAll("[–—-]+", "-")
                .trim()
                .toLowerCase();
    }

    private Locator findDropdownOption(String optionValue) {
        String expected = normalizeDropdownText(optionValue);
        Locator options = page.locator("[role='option'], li.p-dropdown-item, li.p-select-option, .p-dropdown-item, .p-select-option");

        for (int i = 0; i < 30; i++) {
            int count = options.count();
            for (int j = 0; j < count; j++) {
                Locator option = options.nth(j);
                if (!option.isVisible()) continue;
                String actual = normalizeDropdownText(option.innerText());
                if (actual.equals(expected)
                        || actual.startsWith(expected + " ")
                        || actual.contains(" " + expected)
                        || actual.contains(expected)) {
                    return option;
                }
            }
            page.waitForTimeout(100);
        }
        return null;
    }

    public void selectDropdownValue(String sectionName, String dropdownName, String optionValue) {
        Locator section = page.locator("p-card").filter(new Locator.FilterOptions()
                .setHas(page.locator("span.form-header").filter(
                        new Locator.FilterOptions().setHasText(exactPattern(sectionName)))));

        if (section.count() == 0) {
            section = page.locator("section").filter(new Locator.FilterOptions().setHasText(sectionName));
        }

        Locator host = section.locator("xbs-dcloud-dropdown")
                .filter(new Locator.FilterOptions().setHasText(dropdownName)).first();

        Locator dropdown = host.locator("[role='combobox']").first();

        if (dropdown.count() == 0) {
            dropdown = page.getByLabel(dropdownName,
                    new Page.GetByLabelOptions().setExact(false)).first();
        }

        if (dropdown.count() == 0) {
            dropdown = page.locator("xbs-dcloud-dropdown")
                    .filter(new Locator.FilterOptions().setHasText(dropdownName))
                    .locator("[role='combobox']").first();
        }

        if (dropdown.count() == 0) {
            throw new IllegalStateException("Dropdown not found: " + sectionName + " / " + dropdownName);
        }

        Locator visibleDropdown = dropdown.filter(new Locator.FilterOptions().setVisible(true)).last();
        visibleDropdown.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(15000));
        visibleDropdown.click();

        Locator exactOption = page.getByRole(AriaRole.OPTION,
                        new Page.GetByRoleOptions().setName(optionValue).setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true)).first();

        if (exactOption.count() == 0) {
            exactOption = findDropdownOption(optionValue);
        }

        if (exactOption == null || exactOption.count() == 0) {
            String[] words = optionValue.trim().split("\\s+");
            if (!"true".equals(visibleDropdown.getAttribute("aria-expanded"))) {
                visibleDropdown.click();
            }
            page.keyboard().press("Escape");
            visibleDropdown.click();
            page.keyboard().type(words[0], new Keyboard.TypeOptions().setDelay(20));
            page.waitForTimeout(150);
            page.keyboard().press("Enter");
            return;
        }

        exactOption.scrollIntoViewIfNeeded();
        exactOption.click();
    }

    private Locator dropdownSmallByLabel(String fieldName) {
        return page.locator("xbs-dcloud-dropdown")
                .filter(new Locator.FilterOptions().setHasText(fieldName))
                .locator("[role='combobox']")
                .first();
    }

    private Locator dropdownHost(String sectionName, String label) {
        Locator section = page.locator("p-card").filter(new Locator.FilterOptions()
                .setHas(page.locator("span.form-header").filter(
                        new Locator.FilterOptions().setHasText(exactPattern(sectionName)))));

        // Label text, optionally followed by the mandatory " *"
        Pattern labelText = Pattern.compile("^\\s*" + jsEscape(label) + "\\s*\\*?\\s*$");

        return section.locator("xbs-dcloud-dropdown").filter(new Locator.FilterOptions()
                .setHas(page.locator("label").filter(new Locator.FilterOptions().setHasText(labelText))));
    }

    public void verifyDropdownDisplays(String sectionName, String label, String expected) {
        Locator field = dropdownHost(sectionName, label).locator("[role='combobox']");
        assertThat(field).hasText(expected.trim(),
                new LocatorAssertions.HasTextOptions().setTimeout(10_000));
    }

    public void selectSmallDropdown(String sectionName, String fieldName, String optionValue) {
        Locator scope = page.locator("body");
        try {
            page.getByText(sectionName).first().waitFor(new Locator.WaitForOptions().setTimeout(2_000));
            scope = page.locator("xpath=//*[normalize-space(text())='" + sectionName + "']"
                    + "/ancestor::*[.//xbs-dcloud-dropdown][1]");
        } catch (PlaywrightException ignored) {
        }

        Locator host = scope.locator("xbs-dcloud-dropdown")
                .filter(new Locator.FilterOptions().setHasText(fieldName)).first();
        Locator dropdown = host.locator("[role='combobox']").first();
        dropdown.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE).setTimeout(2_000));
        dropdown.click();

        String[] words = optionValue.trim().split("[\\s\\-–—]+");
        String regex = String.join("[\\s\\-–—\\u00A0]+",
                Arrays.stream(words).map(PlaywrightCommonWebElements::jsEscape).toArray(String[]::new));
        Pattern p = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);

        // Options live in the open overlay, not inside the field itself
        Locator option = page.locator("[role='listbox'] [role='option'], [role='option'], li, "
                        + ".p-dropdown-item, .p-select-option")
                .filter(new Locator.FilterOptions().setHasText(optionValue))
                .locator("visible=true")
                .first();

        try {
            option.waitFor(new Locator.WaitForOptions().setTimeout(2_000));
            option.scrollIntoViewIfNeeded();
            option.click(new Locator.ClickOptions().setTimeout(2_000));
            return;
        } catch (PlaywrightException clickFailed) {
            System.out.println("Mouse selection failed: " + clickFailed.getMessage().split("\n")[0]);
        }

        // Fallback: keyboard, which doesn't depend on the option's DOM structure
        if (!"true".equals(dropdown.getAttribute("aria-expanded"))) dropdown.click();
        page.keyboard().type(words[0], new Keyboard.TypeOptions().setDelay(20));   // filters typeahead lists
        page.waitForTimeout(10);
        page.keyboard().press("ArrowDown");
        page.keyboard().press("Enter");
        page.waitForTimeout(10);

    }

    // Section = p-card whose header span (span.form-header) matches the section name.
    private Locator sectionTextField(String section, String label) {
        String normalizedLabel = label.replace(".", "").trim();
        return page.locator(String.format(
                "xpath=//p-card[.//span[contains(@class,'form-header')][normalize-space(.)='%s']]"
                        + "//xbs-dcloud-input-text[.//label//span[translate(normalize-space(.),'.','')='%s']]"
                        + "//input",
                section, normalizedLabel));
    }

    public void enterTextInSectionField(String section, String label, String value) {
        Locator input = sectionTextField(section, label);
        input.fill(value);                      // auto-waits, clears, types, fires Angular input event
        input.blur();                           // commits to the form control
        assertThat(input).hasValue(value);      // also catches the maxlength=15 truncation
    }

    public void clickOnSaveButton(String buttonName) {
        Locator button = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Yes").setExact(true));
        button.click();

        if (buttonName.equalsIgnoreCase("Save")) {
            handleSaveOutcome();
        }
    }

    private void handleSaveOutcome() {
        Locator yes = page.locator(".p-dialog, p-confirmdialog")
                .locator("button.p-button:has(.p-button-label:text-is('Yes')), button:text-is('Yes')")
                .first();
        Locator toast = page.locator(".p-toast-message");
        Locator invalid = page.locator(".p-error, .p-invalid, .ng-invalid.ng-touched");

        // Wait up to 10s for whichever outcome shows first
        long end = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < end) {
            if (yes.isVisible()) {
                yes.click();
                return;
            }
            if (toast.count() > 0 && toast.first().isVisible()) {
                String msg = String.join(" | ", toast.allTextContents());
                // Success toast: nothing to confirm, continue. Error toast: fail with the real reason.
                if (msg.toLowerCase().matches(".*(error|fail|invalid|required|mandatory).*")) {
                    throw new AssertionError("Save failed. Toast: " + msg);
                }
                return;
            }
            page.waitForTimeout(250);
        }

        throw new AssertionError("Save: no confirm dialog and no toast within 10s. "
                + "Validation=" + invalid.allTextContents()
                + " | URL=" + page.url()
                + " | Dialogs=" + page.locator(".p-dialog").count());
    }

    private Locator dropdownByLabel(String fieldName) {
        return page.locator("xbs-dcloud-dropdown")
                .filter(new Locator.FilterOptions().setHasText(fieldName))
                .locator("[role='combobox']")
                .first();
    }

    public void selectDropdown(String fieldName, String optionValue) {
        Locator dropdown = dropdownByLabel(fieldName);
        dropdown.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE).setTimeout(15_000));
        dropdown.click();

        page.getByRole(AriaRole.OPTION)
                .filter(new Locator.FilterOptions().setHasText(optionValue))
                .first()
                .click();
    }

    protected Locator combo(String label) {
        // Try the accessible name first; fall back to the label text inside the XBS dropdown wrapper
        Locator byName = page.getByRole(AriaRole.COMBOBOX,
                new Page.GetByRoleOptions().setName(label).setExact(true));
        Locator byLabelText = page.locator("xbs-dcloud-dropdown")
                .filter(new Locator.FilterOptions().setHasText(
                        Pattern.compile(".*\\b" + jsEscape(label) + "\\b.*", Pattern.CASE_INSENSITIVE)))
                .locator("[role='combobox']");

        Locator combo = byName.or(byLabelText).first();
        combo.waitFor(new Locator.WaitForOptions().setTimeout(10_000));   // waits instead of count()
        return combo;
    }

    private String readValue(Locator locator) {
        try {
            return locator.inputValue().trim();
        } catch (PlaywrightException ignored) {
            return locator.innerText().trim();
        }
    }

    /**
     * Waits until the field shows any text, then returns it.
     */
    public String fieldValue(String label) {
        Locator locator = combo(label);
        long end = System.currentTimeMillis() + 10_000;
        String value = readValue(locator);
        while (value.isEmpty() && System.currentTimeMillis() < end) {
            page.waitForTimeout(200);
            value = readValue(locator);
        }
        return value;
    }

    /**
     * Waits until the field shows the expected text (or 10 seconds pass), then returns what it shows.
     */
    public String fieldValueEventually(String label, String expected) {
        Locator locator = combo(label);
        long end = System.currentTimeMillis() + 10_000;
        String value = readValue(locator);
        while (!value.equals(expected.trim()) && System.currentTimeMillis() < end) {
            page.waitForTimeout(200);
            value = readValue(locator);
        }
        return value;
    }

    public void enterTextInLongTextArea(String sectionName, String fieldName, String value) {
        Locator section = page.locator("p-card").filter(new Locator.FilterOptions()
                .setHas(page.locator("span.form-header").filter(
                        new Locator.FilterOptions().setHasText(exactPattern(sectionName)))));

        Locator textArea = section.locator("xbs-dcloud-input-textarea")
                .filter(new Locator.FilterOptions().setHasText(fieldName))
                .locator("textarea")
                .first();

        textArea.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE).setTimeout(15_000));
        textArea.fill(value);
    }
    public void verifySectionStepOk(String stepNumber, String sectionName) {
        Locator basicDetails = page.locator("button.nav-item[aria-current='true']"
        ).filter(new Locator.FilterOptions().setHasText(sectionName));
        Locator stepOk = basicDetails.locator("i.step-ok");
        stepOk.waitFor(new Locator.WaitForOptions().setTimeout(10_000));
        highlightElementgreen(stepOk);
    }
}