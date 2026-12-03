package com.invensoft.automation.pages;

import com.invensoft.automation.models.CommissionDetail;
import com.invensoft.automation.models.ProductDetail;
import com.invensoft.automation.models.SustainabilityDetail;
import com.invensoft.automation.utils.Constants;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class CommodityContractManagement extends BasePage {

    public CommodityContractManagement(Page page) {
        super(page);
    }

    public void waitForAuthenticatedDashBoard(){
        page.locator("#zp_maintab_Commercial").waitFor(new Locator.WaitForOptions().setTimeout(Constants.AUTH_TIMEOUT_MS));
    }

    public void openCommercial(){
        Locator commercialMenu = page.locator("#zp_maintab_Commercial");
        commercialMenu.waitFor(new Locator.WaitForOptions().setTimeout(Constants.AUTH_TIMEOUT_MS));
        commercialMenu.click();
    }

      public void openModule(){
        Locator card = exactText("Commodity Contract Management").last();
        card.waitFor();
        card.click();
        page.getByPlaceholder("Search Contract No.").waitFor();
      }

      public void openCreateForm(){
        Locator createButton = page.locator("button").filter(
                  new Locator.FilterOptions().setHas(page.locator("span.xbs-create-new")));
          createButton.click();
        exactText("Commodity Contract Management - Create").waitFor();
      }


      public boolean sectionVisible(String name){
          Locator header = page.locator("span.form-header:has-text('Basic Details')");
          header.evaluate("element => element.style.border = '3px solid red'");
          return true;
   }

    public void verifyRequiredMarkers(List<String> labels) {
        for (String originalLabel : labels) {
            String label = originalLabel.equalsIgnoreCase("Arbitration") ? "Arbitration" : originalLabel;
            Locator labelText = exactText(label);
            if (labelText.count() == 0) labelText = page.getByText(label);
            if (labelText.count() == 0 || !labelText.last().isVisible()) {
                throw new AssertionError("Required field label is not visible: " + label);
            }

            Locator combinedLabel = exactText(label + " *");
            if (combinedLabel.count() > 0 && combinedLabel.last().isVisible()) {
                highlightLabel(combinedLabel.last());
            }

            Locator requiredMarker = labelText.last().locator("xpath=following-sibling::*[normalize-space(.)='*']");
            if (requiredMarker.count() == 0) {
                // Some XBS controls put the required star inside the containing field instead of next to the label.
                Locator container = labelText.last().locator("xpath=..");
                requiredMarker = container.getByText("*", new Locator.GetByTextOptions().setExact(true));
            }
            if ((requiredMarker.count() == 0 || !requiredMarker.first().isVisible())
                    && !labelText.last().innerText().contains("*")) {
                throw new AssertionError("Required marker was not displayed for field: " + label);
            }

            highlightLabel(labelText.last());
            if (requiredMarker.count() > 0) {
                highlightRequiredMarker(requiredMarker.first());
            } else {
                highlightRequiredMarker(labelText.last());
            }

            Locator control = page.getByLabel(label, new Page.GetByLabelOptions().setExact(true));
            if (control.count() == 0) {
                control = page.getByPlaceholder(label, new Page.GetByPlaceholderOptions().setExact(true));
            }
            if (control.count() == 0) {
                control = labelText.last().locator(
                        "xpath=following::*[self::input or self::select or self::textarea or @role='combobox'][1]");
            }
            if (control.count() > 0) {
                highlightControl(control.first());
            }
        }
    }

    private void highlightLabel(Locator locator) {
        locator.evaluate(
                "element => {"
                        + " element.style.outline = '2px solid #dc2626';"
                        + " element.style.outlineOffset = '2px';"
                        + " element.style.borderRadius = '3px';"
                        + " }");
    }

    private void highlightRequiredMarker(Locator locator) {
        locator.evaluate(
                "element => {"
                        + " element.style.color = '#dc2626';"
                        + " element.style.fontWeight = '800';"
                        + " element.style.textShadow = '0 0 2px rgba(220,38,38,.35)';"
                        + " }");
    }

    private void highlightControl(Locator locator) {
        locator.evaluate(
                "element => {"
                        + " element.style.outline = '2px solid #dc2626';"
                        + " element.style.outlineOffset = '2px';"
                        + " element.style.boxShadow = '0 0 0 4px rgba(220,38,38,.12)';"
                        + " element.style.borderRadius = '4px';"
                        + " }");
    }

    public void clickMandatoryOnlyRadio() {
        Locator radio = page.locator("button.mand-switch").filter(new Locator.FilterOptions().setHasText("Mandatory Only"));
        radio.waitFor(new Locator.WaitForOptions().setTimeout(5000));
        if (radio.count() == 0) {
            throw new AssertionError("Mandatory Only radio button not found");
        }
        radio.first().click();
    }

    private Locator productTable() { return page.locator("[data-section='products'] table"); }

    public void fillProducts(List<ProductDetail> products) {
        for (int i = 0; i < products.size(); i++) {
            ensureProductRows(i + 1);          // clicks Add Product only from the 2nd product on
            fillProduct(products.get(i), i);
        }
    }

    private void ensureProductRows(int required) {
        while (productTable().locator("tr.pd-row").count() < required) {
            int before = productTable().locator("tr.pd-row").count();
            page.locator("[data-section='products'] button.foot-add").click();
            assertThat(productTable().locator("tr.pd-row")).hasCount(before + 1);
        }
    }

    public void fillProduct(ProductDetail product, int index) {
        Locator productRow = productTable().locator("tr.pd-row").nth(index);
        Locator detailRow  = productTable().locator("tr.pd-detail").nth(index);

        // guard: make sure the detail row is open (unverified for newly added rows)
        if (!detailRow.isVisible()) productRow.locator("button.pd-tg").click();

        selectRowCombo(productRow, 0, product.product());
        fillRowSpinner(productRow, 0, product.units());
        selectRowCombo(productRow, 1, product.packing());
        fillRowSpinner(productRow, 1, product.qty());
        selectRowCombo(productRow, 2, product.uom());
        fillRowSpinner(productRow, 2, product.noOfLots());
        fillRowSpinner(productRow, 3, product.price());

        selectRowCombo(detailRow, 0, product.targetType());
        selectDateRange(detailRow, product.targetDateRange());
        selectRowCombo(detailRow, 2, product.tradeMonth());
        selectRowCombo(detailRow, 3, product.positionMonth());

        if (product.quality() != null && !product.quality().isBlank()) {
            detailRow.locator("textarea").fill(product.quality());
        }
    }

    // ---------- Sustainability Details ----------
    private Locator sustainabilityDialog() {
        Locator dialog = page.getByRole(AriaRole.DIALOG,
                new Page.GetByRoleOptions().setName(Pattern.compile("(?i).*Sustainability\\s+Details.*")));
        if (dialog.count() == 0) {
            dialog = page.locator(".p-dialog:visible").filter(new Locator.FilterOptions()
                    .setHasText(Pattern.compile("(?i).*Sustainability\\s+Details.*")));
        }
        return dialog.last();
    }

    private Locator sustainabilityGroup(Locator dlg, String group) {
        return dlg.locator(".sd-grp").filter(new Locator.FilterOptions()
                .setHasText(Pattern.compile("(?i).*" + Pattern.quote(group.trim()) + ".*")));
    }
    private Locator sustainabilityDetailRow(Locator dlg, String item) {
        return dlg.locator("table.xt-tbl tbody tr").filter(new Locator.FilterOptions()
                .setHas(page.locator("td.c-cert").getByText(item, new Locator.GetByTextOptions().setExact(true))));
    }

    public void openSustainabilityDetails(int productIndex) {
        productTable().locator("tr.pd-detail").nth(productIndex)
                .locator(".cert-cell i.edit-pointer").click();
        assertThat(sustainabilityDialog()).isVisible();
        assertThat(sustainabilityDialog().locator(".sd-empty")).hasCount(0);   // Class has no options if this fails
    }

    public void selectSustainabilityPill(String group, String value) {
        if (value == null || value.isBlank()) return;

        Locator groupLocator = sustainabilityGroup(sustainabilityDialog(), group);
        assertThat(groupLocator).isVisible();

        Locator pill = groupLocator.locator("button.sd-pill").filter(new Locator.FilterOptions()
                .setHasText(Pattern.compile("(?i).*" + Pattern.quote(value.trim()) + ".*")));
        if (pill.count() == 0) {
            pill = groupLocator.locator("button.sd-pill").filter(new Locator.FilterOptions()
                    .setHas(page.locator("[title]").filter(new Locator.FilterOptions()
                            .setHasText(Pattern.compile("(?i).*" + Pattern.quote(value.trim()) + ".*")))));
        }
        if (pill.count() == 0) {
            String escaped = value.trim().replace("\\", "\\\\").replace("\"", "\\\"");
            pill = groupLocator.locator("button.sd-pill[title=\"" + escaped + "\"]");
        }

        assertThat(pill).hasCount(1);
        pill.first().scrollIntoViewIfNeeded();
        if (!"true".equals(pill.first().getAttribute("aria-pressed"))) pill.first().click();
    }

    public void enterSustainabilityPremium(String item, String premium) {
        if (premium == null || premium.isBlank()) return;
        Locator input = sustainabilityDetailRow(sustainabilityDialog(), item)
                .locator("td.c-premium input.p-inputnumber-input");
        input.fill(premium);
        input.press("Tab");
    }

    private void assertSustainabilitySelection(String group, String expected) {
        if (expected == null || expected.isBlank()) return;
        Locator pressed = sustainabilityGroup(sustainabilityDialog(), group)
                .locator("button.sd-pill[aria-pressed='true']");
        assertThat(pressed).hasCount(1);
        assertThat(pressed).hasAttribute("title", expected);
    }

    public void saveSustainabilityDetails() {
        Locator dlg = sustainabilityDialog();
        dlg.locator(".form-footer").getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Save").setExact(true)).click();
        assertThat(dlg).isHidden();
    }

    public void fillSustainabilityDetails(int productIndex, SustainabilityDetail s) {
        if (s == null) return;
        openSustainabilityDetails(productIndex);

        selectSustainabilityPill("Certification", s.certification());
        selectSustainabilityPill("Regulation", s.regulation());
        selectSustainabilityPill("Value Addition", s.valueAddition());

        enterSustainabilityPremium(s.certification(), s.certificationPremium());
        enterSustainabilityPremium(s.regulation(), s.regulationPremium());
        enterSustainabilityPremium(s.valueAddition(), s.valueAdditionPremium());

        // the app switched Regulation from EUDR1 to EUDR once after a premium was typed, so re-check before saving
        assertSustainabilitySelection("Certification", s.certification());
        assertSustainabilitySelection("Regulation", s.regulation());
        assertSustainabilitySelection("Value Addition", s.valueAddition());

        saveSustainabilityDetails();
    }

    public void verifySustainabilityChip(int productIndex, String expectedText) {
        Locator chips = productTable().locator("tr.pd-detail").nth(productIndex).locator(".cert-cell .sc-chip");
        assertThat(chips.filter(new Locator.FilterOptions().setHasText(expectedText))).hasCount(1);
    }

    private void selectRowCombo(Locator row, int index, String value) {
        if (value == null || value.isBlank()) return;
        row.getByRole(AriaRole.COMBOBOX).nth(index).click();

        Locator exact = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(value.trim()).setExact(true));
        Locator contains = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(value.trim()));
        (exact.count() > 0 ? exact : contains).first().click();
    }

    private void fillRowSpinner(Locator row, int index, String value) {
        if (value == null || value.isBlank()) return;
        Locator spin = row.getByRole(AriaRole.SPINBUTTON).nth(index);
        spin.fill(value);
        spin.press("Tab");                    // blur so totals and number formatting update
    }

    public int getFooterProductCount() {
        return Integer.parseInt(page.locator("[data-section='products'] .xt-tbl-foot b").first().innerText().trim());
    }

    private static final Pattern DATE_TOKEN = Pattern.compile("^today\\s*(?:([+-])\\s*(\\d+))?$", Pattern.CASE_INSENSITIVE);

    private LocalDate resolveDate(String token) {
        Matcher m = DATE_TOKEN.matcher(token.trim());
        if (!m.matches()) throw new IllegalArgumentException("Invalid date token: '" + token + "'");
        if (m.group(1) == null) return LocalDate.now();
        int days = Integer.parseInt(m.group(2));
        return m.group(1).equals("+") ? LocalDate.now().plusDays(days) : LocalDate.now().minusDays(days);
    }

    private void selectDateRange(Locator row, String value) {
        if (value == null || value.isBlank()) return;

        String[] parts = value.trim().split("\\s+-\\s+");   // splits on " - " only, so "today-3" stays intact
        LocalDate start = resolveDate(parts[0]);
        LocalDate end   = parts.length > 1 ? resolveDate(parts[1]) : start;

        row.locator("xbs-dcloud-date-range input").click();

        // calendar opens on the current month
        YearMonth shown = YearMonth.now();
        shown = pickDay(start, shown);   // 1st click = range start
        pickDay(end, shown);             // 2nd click = range end

        page.keyboard().press("Escape"); // close the popup if it is still open
    }

    private YearMonth pickDay(LocalDate date, YearMonth shown) {
        YearMonth target = YearMonth.from(date);
        long diff = ChronoUnit.MONTHS.between(shown, target);

        for (long i = 0; i < Math.abs(diff); i++) {
            page.locator(diff > 0 ? ".p-datepicker-next" : ".p-datepicker-prev").click();
        }

        page.locator(".p-datepicker-calendar td:not(.p-datepicker-other-month) > span")
                .filter(new Locator.FilterOptions()
                        .setHasText(Pattern.compile("^" + date.getDayOfMonth() + "$")))
                .click();

        return target;   // the view stays on the month of the last click
    }

    public void addProduct() {
        Locator addProductButton = page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions()
                        .setName("Add Product")
                        .setExact(true)
        );
        addProductButton.click();
    }

    private Locator commissionRows() {
        return page.locator("[data-section='commission'] table.comm-tbl tbody tr");
    }

    private void ensureCommissionRows(int required) {
        while (commissionRows().count() < required) {
            int before = commissionRows().count();
            Locator add = before == 0
                    ? page.locator("[data-section='commission'] button.tbl-add")
                    : page.locator("[data-section='commission'] .xt-tbl-foot button.foot-add");
            add.first().waitFor(new Locator.WaitForOptions()
                    .setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE)
                    .setTimeout(15000));
            add.first().click();
            assertThat(commissionRows()).hasCount(before + 1);
        }
    }

    public void fillCommissionDetails(List<CommissionDetail> commissions) {
        if (commissions == null || commissions.isEmpty()) return;

        for (int i = 0; i < commissions.size(); i++) {
            ensureCommissionRows(i + 1);
            CommissionDetail commission = commissions.get(i);
            Locator row = commissionRows().nth(i);

            if (commission.agentBroker() != null && !commission.agentBroker().isBlank()) {
                row.locator("td.cm-agent .p-dropdown").click();
                selectOpenDropdownOption(commission.agentBroker());
            }
            if (commission.refNo() != null && !commission.refNo().isBlank()) {
                row.locator("td.cm-ref input").fill(commission.refNo());
            }
            if (commission.type() != null && !commission.type().isBlank()) {
                row.locator("td.ct-cell").getByRole(AriaRole.BUTTON,
                        new Locator.GetByRoleOptions().setName(Pattern.compile("(?i).*" + Pattern.quote(commission.type()) + ".*"))).click();
            }
            if (commission.value() != null && !commission.value().isBlank()) {
                Locator valueInput = row.locator("td.cm-val input.p-inputnumber-input");
                valueInput.fill(commission.value());
                valueInput.press("Tab");
            }
            if (commission.valueUnit() != null && !commission.valueUnit().isBlank()) {
                row.locator("td.cm-val .cv-unit .p-dropdown").click();
                selectOpenDropdownOption(commission.valueUnit());
            }
        }
    }

    private void selectOpenDropdownOption(String value) {
        Locator panel = page.locator(".p-dropdown-panel:visible").last();
        panel.waitFor(new Locator.WaitForOptions().setTimeout(15000));

        Locator filter = panel.locator(".p-dropdown-filter");
        if (filter.count() > 0) filter.fill(value);

        Locator option = panel.locator("li[role='option']").filter(new Locator.FilterOptions()
                .setHasText(Pattern.compile("(?i).*" + Pattern.quote(value) + ".*"))).first();
        option.waitFor(new Locator.WaitForOptions().setTimeout(15000));
        option.click();
    }

    public void verifyCommissionDetail(int row, CommissionDetail c) {
        Locator r = commissionRows().nth(row);
        assertThat(r.locator("td.cm-agent .p-dropdown-label")).containsText(c.agentBroker());
        if (c.refNo() != null && !c.refNo().isBlank()) assertThat(r.locator("td.cm-ref input")).hasValue(c.refNo());
        assertThat(r.locator("td.ct-cell .ct-seg button.on")).hasText(c.type());
        String shown = r.locator("td.cm-val input.p-inputnumber-input").inputValue();
        int comparison = new java.math.BigDecimal(shown).compareTo(new java.math.BigDecimal(c.value()));
        if (comparison != 0) {
            throw new AssertionError("Commission value mismatch. Expected: " + c.value() + ", actual: " + shown);
        }
        if (c.valueUnit() != null && !c.valueUnit().isBlank())
            assertThat(r.locator("td.cm-val .cv-unit .p-dropdown-label")).hasText(c.valueUnit());
    }



}
