package com.vaultx.service;

import com.vaultx.model.Credential;
import com.vaultx.model.CredentialCategory;
import com.vaultx.model.SecurityReport;

import java.util.List;
import java.util.Optional;

/**
 * Service contract for managing stored credentials and performing security audits.
 * Decouples the UI from the database/storage layer.
 */
public interface VaultService {

    List<Credential> getAllCredentials();

    Optional<Credential> getCredentialById(String id);

    Credential saveCredential(Credential credential);

    boolean deleteCredential(String id);

    List<Credential> searchCredentials(String query, CredentialCategory category, boolean onlyFavorites, String sortBy);

    SecurityReport generateSecurityReport();

    void addVaultChangeListener(VaultChangeListener listener);

    void removeVaultChangeListener(VaultChangeListener listener);

    void toggleFavorite(String id);
}
