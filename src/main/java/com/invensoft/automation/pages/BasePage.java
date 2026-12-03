package com.invensoft.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.util.Objects;

/** Shared, label-first interactions for XBS pages. */
public abstract class BasePage {
    protected final Page page;

    protected BasePage(Page page) {
        this.page = Objects.requireNonNull(page, "page must not be null");
    }

    protected Locator exactText(String text) {
        return page.getByText(requireLabel(text), new Page.GetByTextOptions().setExact(true));
    }

    protected Locator field(String label) {
        label = requireLabel(label);
        Locator labeled = page.getByLabel(label, new Page.GetByLabelOptions().setExact(true));
        if (labeled.count() > 0) {
            return labeled.first();
        }
        Locator placeholder = page.getByPlaceholder(label, new Page.GetByPlaceholderOptions().setExact(true));
        if (placeholder.count() > 0) {
            return placeholder.first();
        }
        Locator text = exactText(label);
        if (text.count() == 0) {
            throw new IllegalStateException("No field found for label: " + label);
        }
        Locator followingInput = text.last().locator("xpath=following::input[1]");
        if (followingInput.count() > 0) {
            return followingInput;
        }
        Locator followingTextArea = text.last().locator("xpath=following::textarea[1]");
        if (followingTextArea.count() > 0) {
            return followingTextArea;
        }
        throw new IllegalStateException("No editable control found for label: " + label);
    }

    protected void fill(String label, String value) {
        field(label).fill(Objects.requireNonNull(value, "value must not be null"));
    }

    protected Locator combo(String label) {
        label = requireLabel(label);
        Locator combo = page.getByRole(AriaRole.COMBOBOX,
                new Page.GetByRoleOptions().setName(label).setExact(true));
        if (combo.count() == 0) {
            throw new IllegalStateException("No dropdown found for label: " + label);
        }
        return combo.first();
    }

    protected void choose(String label, String value) {
        if (value == null || value.isBlank()) return;
        Locator dropdown = combo(label);
        dropdown.click();
        Locator option = page.getByRole(AriaRole.OPTION,
                new Page.GetByRoleOptions().setName(value).setExact(true));
        if (option.count() == 0) {
            option = page.getByRole(AriaRole.OPTION).filter(
                    new Locator.FilterOptions().setHasText(value));
        }
        if (option.count() == 0) option = exactText(value);
        if (option.count() == 0) {
            throw new IllegalStateException("No option containing '" + value + "' for " + label);
        }
        option.first().click();
    }

    protected Locator button(String name) {
        return page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName(requireLabel(name)).setExact(true));
    }

    private String requireLabel(String label) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label must not be null or blank");
        }
        return label;
    }
}
