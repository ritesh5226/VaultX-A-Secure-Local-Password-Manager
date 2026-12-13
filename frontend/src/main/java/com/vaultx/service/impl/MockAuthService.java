package com.vaultx.service.impl;

import com.vaultx.model.VaultUser;
import com.vaultx.service.AuthService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Mock authentication service simulating Argon2id verification and session tracking.
 * Ready to be swapped with a real backend service.
 */
public class MockAuthService implements AuthService {

    // Default master password for university project demonstration
    public static final String DEFAULT_MASTER_PASSWORD = "vaultx123";

    private boolean unlocked = false;
    private VaultUser currentUser = null;
    private final List<SessionListener> listeners = new ArrayList<>();

    public MockAuthService() {
        this.currentUser = new VaultUser(
                "usr_01HX98Z",
                "Alex Morgan",
                "alex.morgan@cybersec.io",
                "Security Architect",
                "AM"
        );
    }

    @Override
    public boolean authenticate(char[] masterPassword) {
        if (masterPassword == null) return false;

        char[] expected = DEFAULT_MASTER_PASSWORD.toCharArray();
        boolean matches = Arrays.equals(masterPassword, expected);

        // Security hygiene: zero out memory
        Arrays.fill(masterPassword, '\0');

        if (matches) {
            this.unlocked = true;
            notifyUnlocked();
            return true;
        }
        return false;
    }

    @Override
    public void lockVault() {
        this.unlocked = false;
        notifyLocked();
    }

    @Override
    public boolean isUnlocked() {
        return unlocked;
    }

    @Override
    public VaultUser getCurrentUser() {
        return currentUser;
    }

    @Override
    public void addSessionListener(SessionListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    private void notifyUnlocked() {
        for (SessionListener listener : listeners) {
            listener.onVaultUnlocked(currentUser);
        }
    }

    private void notifyLocked() {
        for (SessionListener listener : listeners) {
            listener.onVaultLocked();
        }
    }
}
