package com.vaultx.service;

import com.vaultx.model.Credential;

/**
 * Listener interface for reacting to vault data changes (add, edit, delete).
 */
public interface VaultChangeListener {
    void onVaultChanged();
    default void onCredentialAdded(Credential credential) { onVaultChanged(); }
    default void onCredentialUpdated(Credential credential) { onVaultChanged(); }
    default void onCredentialDeleted(String id) { onVaultChanged(); }
}
