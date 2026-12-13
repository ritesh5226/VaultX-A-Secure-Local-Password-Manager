package com.vaultx.model;

/**
 * Categories for credentials stored in VaultX.
 */
public enum CredentialCategory {
    LOGINS("Logins", "Account credentials for web services and apps"),
    CREDIT_CARDS("Credit Cards", "Payment methods, credit cards, and banking"),
    SECURE_NOTES("Secure Notes", "Encrypted private memos, recovery keys, and PINs"),
    SERVERS("Servers & API", "SSH keys, server credentials, and API tokens");

    private final String displayName;
    private final String description;

    CredentialCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
