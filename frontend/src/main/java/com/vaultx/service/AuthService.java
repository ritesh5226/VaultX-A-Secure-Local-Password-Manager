package com.vaultx.service;

import com.vaultx.model.VaultUser;

/**
 * Service contract for master-password authentication and vault session state.
 */
public interface AuthService {

    boolean authenticate(char[] masterPassword);

    void lockVault();

    boolean isUnlocked();

    VaultUser getCurrentUser();

    void addSessionListener(SessionListener listener);

    interface SessionListener {
        void onVaultUnlocked(VaultUser user);
        void onVaultLocked();
    }
}
