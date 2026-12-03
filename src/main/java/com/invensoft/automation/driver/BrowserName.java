package com.invensoft.automation.driver;

import java.util.Arrays;
import java.util.Locale;

/** Browsers the framework can launch. The value comes from config ("browser=chrome") or -Dbrowser=edge. */
public enum BrowserName {
    CHROMIUM,
    CHROME,
    EDGE,
    FIREFOX,
    WEBKIT;

    public static BrowserName from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Browser name is missing. Supported browsers: " + Arrays.toString(values()));
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unsupported browser '" + value + "'. Supported browsers: " + Arrays.toString(values()), e);
        }
    }

    /** Chrome, Edge and Chromium all accept Chromium command-line switches. */
    public boolean isChromiumBased() {
        return this == CHROMIUM || this == CHROME || this == EDGE;
    }
}
