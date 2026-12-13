package com.vaultx.model;

/**
 * Stores user preferences and application security configuration.
 */
public class UserSettings {
    private String themeName;
    private int autoLockMinutes;
    private int clipboardClearSeconds;
    private boolean biometricEnabled;
    private boolean requireMasterPasswordOnExport;
    private boolean compactView;

    public UserSettings() {
        this.themeName = "Midnight Violet";
        this.autoLockMinutes = 5;
        this.clipboardClearSeconds = 30;
        this.biometricEnabled = true;
        this.requireMasterPasswordOnExport = true;
        this.compactView = false;
    }

    public String getThemeName() {
        return themeName;
    }

    public void setThemeName(String themeName) {
        this.themeName = themeName;
    }

    public int getAutoLockMinutes() {
        return autoLockMinutes;
    }

    public void setAutoLockMinutes(int autoLockMinutes) {
        this.autoLockMinutes = autoLockMinutes;
    }

    public int getClipboardClearSeconds() {
        return clipboardClearSeconds;
    }

    public void setClipboardClearSeconds(int clipboardClearSeconds) {
        this.clipboardClearSeconds = clipboardClearSeconds;
    }

    public boolean isBiometricEnabled() {
        return biometricEnabled;
    }

    public void setBiometricEnabled(boolean biometricEnabled) {
        this.biometricEnabled = biometricEnabled;
    }

    public boolean isRequireMasterPasswordOnExport() {
        return requireMasterPasswordOnExport;
    }

    public void setRequireMasterPasswordOnExport(boolean requireMasterPasswordOnExport) {
        this.requireMasterPasswordOnExport = requireMasterPasswordOnExport;
    }

    public boolean isCompactView() {
        return compactView;
    }

    public void setCompactView(boolean compactView) {
        this.compactView = compactView;
    }
}
