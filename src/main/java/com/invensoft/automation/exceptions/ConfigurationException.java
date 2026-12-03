package com.invensoft.automation.exceptions;

/** Thrown when configuration is missing or unreadable. Messages never contain secret values. */
public class ConfigurationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ConfigurationException(String message) {
        super(message);
    }

    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
