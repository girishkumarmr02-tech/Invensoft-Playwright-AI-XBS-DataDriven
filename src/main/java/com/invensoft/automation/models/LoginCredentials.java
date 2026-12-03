package com.invensoft.automation.models;

/** Credentials actually typed into the login form. toString never reveals the password. */
public record LoginCredentials(String username, String password) {

    @Override
    public String toString() {
        return "LoginCredentials[username=" + username + ", password=****]";
    }
}
