package com.vaultx.service.impl;

import com.vaultx.model.Credential;
import com.vaultx.model.CredentialCategory;
import com.vaultx.model.PasswordStrength;
import com.vaultx.model.SecurityReport;
import com.vaultx.service.PasswordGeneratorService;
import com.vaultx.service.VaultChangeListener;
import com.vaultx.service.VaultService;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * In-memory Mock implementation of VaultService loaded with realistic enterprise data.
 * Easily swappable with a MySQL / REST backend.
 */
public class MockVaultService implements VaultService {

    private final Map<String, Credential> credentials = new LinkedHashMap<>();
    private final List<VaultChangeListener> listeners = new CopyOnWriteArrayList<>();
    private final PasswordGeneratorService generatorService;

    public MockVaultService(PasswordGeneratorService generatorService) {
        this.generatorService = generatorService;
        initMockData();
    }

    private void initMockData() {
        addMock(new Credential(
                "cred_01",
                "GitHub Enterprise",
                "https://github.com",
                "alex.morgan@cybersec.io",
                "k9#mP$99vL*xQ2!aZ",
                CredentialCategory.LOGINS,
                "Company organization account with 2FA enabled on YubiKey.",
                true,
                LocalDateTime.now().minusDays(45),
                LocalDateTime.now().minusDays(2)
        ));

        addMock(new Credential(
                "cred_02",
                "AWS Production Console",
                "https://aws.amazon.com",
                "iam-admin-prod@cloudcorp.internal",
                "T7#kL9$wZ!pM88&vR4@x",
                CredentialCategory.SERVERS,
                "Root IAM account for US-East-1 Kubernetes production cluster.",
                true,
                LocalDateTime.now().minusDays(60),
                LocalDateTime.now().minusDays(5)
        ));

        addMock(new Credential(
                "cred_03",
                "Google Workspace",
                "https://workspace.google.com",
                "alex.morgan@cybersec.io",
                "G8*vX3#pL9!mK7$qW",
                CredentialCategory.LOGINS,
                "Corporate Gmail, Drive and Cloud identity SSO.",
                false,
                LocalDateTime.now().minusDays(90),
                LocalDateTime.now().minusDays(10)
        ));

        addMock(new Credential(
                "cred_04",
                "Stripe Payments API",
                "https://dashboard.stripe.com",
                "billing-ops@cybersec.io",
                "mock_stripe_key_88f9a0c21b3d4e5f7a99b2c4d6",
                CredentialCategory.SERVERS,
                "Restricted key for checkout and subscription webhooks.",
                false,
                LocalDateTime.now().minusDays(120),
                LocalDateTime.now().minusDays(14)
        ));

        addMock(new Credential(
                "cred_05",
                "Slack Enterprise Grid",
                "https://cybersec.slack.com",
                "alex.morgan@cybersec.io",
                "SlackSummer2025!",
                CredentialCategory.LOGINS,
                "Internal engineering communication channels.",
                false,
                LocalDateTime.now().minusDays(150),
                LocalDateTime.now().minusDays(30)
        ));

        // Intentionally weak & reused credentials to showcase Security Center features
        addMock(new Credential(
                "cred_06",
                "Netflix Family",
                "https://netflix.com",
                "alex.personal@gmail.com",
                "netflix123",
                CredentialCategory.LOGINS,
                "Personal streaming account - shared with family.",
                false,
                LocalDateTime.now().minusDays(200),
                LocalDateTime.now().minusDays(95)
        ));

        addMock(new Credential(
                "cred_07",
                "Spotify Premium",
                "https://spotify.com",
                "alex.personal@gmail.com",
                "netflix123",
                CredentialCategory.LOGINS,
                "Music streaming - WARNING: Reused password detected!",
                false,
                LocalDateTime.now().minusDays(220),
                LocalDateTime.now().minusDays(110)
        ));

        addMock(new Credential(
                "cred_08",
                "ProtonMail Encrypted",
                "https://mail.proton.me",
                "alex.sec@proton.me",
                "P9#vC!77qX$kL2&mR8@z",
                CredentialCategory.LOGINS,
                "Encrypted offline communications mailbox.",
                true,
                LocalDateTime.now().minusDays(30),
                LocalDateTime.now().minusDays(1)
        ));

        addMock(new Credential(
                "cred_09",
                "Corporate Platinum Visa",
                "https://chase.com",
                "Alex Morgan",
                "4532 8901 2345 6789",
                CredentialCategory.CREDIT_CARDS,
                "CVV: 782 | Exp: 09/28 | Billing ZIP: 94107",
                true,
                LocalDateTime.now().minusDays(80),
                LocalDateTime.now().minusDays(8)
        ));

        addMock(new Credential(
                "cred_10",
                "Cold Storage Seed Phrase",
                "",
                "Hardware Wallet",
                "alpha ocean velvet dynamic crystal canyon orbit quantum silver galaxy harbor echo",
                CredentialCategory.SECURE_NOTES,
                "Emergency recovery mnemonic seed phrase for Ledger hardware security module.",
                true,
                LocalDateTime.now().minusDays(365),
                LocalDateTime.now().minusDays(120)
        ));

        addMock(new Credential(
                "cred_11",
                "Figma Design System",
                "https://figma.com",
                "alex.morgan@cybersec.io",
                "F1gma*Pro*2026",
                CredentialCategory.LOGINS,
                "UI/UX product design collaboration library.",
                false,
                LocalDateTime.now().minusDays(40),
                LocalDateTime.now().minusDays(4)
        ));
    }

    private void addMock(Credential cred) {
        credentials.put(cred.getId(), cred);
    }

    @Override
    public List<Credential> getAllCredentials() {
        return new ArrayList<>(credentials.values());
    }

    @Override
    public Optional<Credential> getCredentialById(String id) {
        return Optional.ofNullable(credentials.get(id));
    }

    @Override
    public Credential saveCredential(Credential credential) {
        if (credential == null) throw new IllegalArgumentException("Credential cannot be null");
        if (credential.getId() == null || credential.getId().trim().isEmpty()) {
            credential.setId(UUID.randomUUID().toString());
            credential.setCreatedAt(LocalDateTime.now());
        }
        credential.setUpdatedAt(LocalDateTime.now());
        credentials.put(credential.getId(), credential);
        notifyChanged();
        return credential;
    }

    @Override
    public boolean deleteCredential(String id) {
        Credential removed = credentials.remove(id);
        if (removed != null) {
            notifyChanged();
            return true;
        }
        return false;
    }

    @Override
    public List<Credential> searchCredentials(String query, CredentialCategory category, boolean onlyFavorites, String sortBy) {
        return credentials.values().stream()
                .filter(c -> {
                    if (onlyFavorites && !c.isFavorite()) return false;
                    if (category != null && c.getCategory() != category) return false;
                    if (query != null && !query.trim().isEmpty()) {
                        String q = query.trim().toLowerCase();
                        boolean matchTitle = c.getTitle() != null && c.getTitle().toLowerCase().contains(q);
                        boolean matchUser = c.getUsername() != null && c.getUsername().toLowerCase().contains(q);
                        boolean matchUrl = c.getUrl() != null && c.getUrl().toLowerCase().contains(q);
                        boolean matchNotes = c.getNotes() != null && c.getNotes().toLowerCase().contains(q);
                        return matchTitle || matchUser || matchUrl || matchNotes;
                    }
                    return true;
                })
                .sorted((a, b) -> {
                    if ("Name Z-A".equalsIgnoreCase(sortBy)) {
                        return b.getTitle().compareToIgnoreCase(a.getTitle());
                    } else if ("Strength (High)".equalsIgnoreCase(sortBy)) {
                        int sA = generatorService.calculateStrength(a.getPassword()).getLevel();
                        int sB = generatorService.calculateStrength(b.getPassword()).getLevel();
                        return Integer.compare(sB, sA);
                    } else if ("Strength (Low)".equalsIgnoreCase(sortBy)) {
                        int sA = generatorService.calculateStrength(a.getPassword()).getLevel();
                        int sB = generatorService.calculateStrength(b.getPassword()).getLevel();
                        return Integer.compare(sA, sB);
                    } else if ("Recently Modified".equalsIgnoreCase(sortBy)) {
                        return b.getUpdatedAt().compareTo(a.getUpdatedAt());
                    }
                    // Default Name A-Z
                    return a.getTitle().compareToIgnoreCase(b.getTitle());
                })
                .collect(Collectors.toList());
    }

    @Override
    public SecurityReport generateSecurityReport() {
        SecurityReport report = new SecurityReport();
        List<Credential> all = getAllCredentials();
        report.setTotalCredentials(all.size());

        if (all.isEmpty()) {
            report.setOverallScore(100);
            return report;
        }

        int strongCount = 0;
        int weakCount = 0;
        int oldPasswordCount = 0;

        // Track password frequencies to detect reuse
        Map<String, List<Credential>> passwordMap = new HashMap<>();
        LocalDateTime ninetyDaysAgo = LocalDateTime.now().minusDays(90);

        for (Credential c : all) {
            String pwd = c.getPassword();
            PasswordStrength strength = generatorService.calculateStrength(pwd);

            if (strength == PasswordStrength.STRONG || strength == PasswordStrength.VERY_STRONG) {
                strongCount++;
            } else if (strength == PasswordStrength.WEAK || strength == PasswordStrength.VERY_WEAK) {
                weakCount++;
                report.getVulnerabilities().add(new SecurityReport.Vulnerability(
                        c,
                        "Weak Master Password",
                        "Entropy is too low (" + strength.getLabel() + "). Susceptible to brute force dictionary attacks.",
                        SecurityReport.Vulnerability.Severity.HIGH
                ));
            }

            if (c.getUpdatedAt().isBefore(ninetyDaysAgo)) {
                oldPasswordCount++;
            }

            if (pwd != null && !pwd.trim().isEmpty()) {
                passwordMap.computeIfAbsent(pwd, k -> new ArrayList<>()).add(c);
            }
        }

        int reusedCount = 0;
        for (Map.Entry<String, List<Credential>> entry : passwordMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                reusedCount += entry.getValue().size();
                for (Credential c : entry.getValue()) {
                    report.getVulnerabilities().add(new SecurityReport.Vulnerability(
                            c,
                            "Password Reused Across Multiple Accounts",
                            "Identical credentials used across " + entry.getValue().size() + " accounts including " +
                                    entry.getValue().stream().map(Credential::getTitle).collect(Collectors.joining(", ")),
                            SecurityReport.Vulnerability.Severity.CRITICAL
                    ));
                }
            }
        }

        report.setStrongCount(strongCount);
        report.setWeakCount(weakCount);
        report.setReusedCount(reusedCount);
        report.setOldPasswordCount(oldPasswordCount);

        // Security score calculation
        double base = 100.0;
        base -= (weakCount * 12.0);
        base -= (reusedCount * 15.0);
        base -= (oldPasswordCount * 4.0);
        int finalScore = Math.max(15, Math.min(100, (int) Math.round(base)));
        report.setOverallScore(finalScore);

        // Actionable Recommendations
        if (reusedCount > 0) {
            report.getRecommendations().add(new SecurityReport.Recommendation(
                    "Resolve Reused Credentials",
                    "You have " + reusedCount + " accounts sharing the same password. If one is breached, all are compromised.",
                    "Review Reused",
                    "CRITICAL"
            ));
        }
        if (weakCount > 0) {
            report.getRecommendations().add(new SecurityReport.Recommendation(
                    "Upgrade Weak Passwords",
                    weakCount + " credentials have low complexity or length. Upgrade them with 20+ character generated passwords.",
                    "Fix Weak",
                    "HIGH"
            ));
        }
        if (oldPasswordCount > 0) {
            report.getRecommendations().add(new SecurityReport.Recommendation(
                    "Rotate Stale Passwords",
                    oldPasswordCount + " credentials have not been updated in over 90 days. Regular rotation prevents persistent compromise.",
                    "Rotate Now",
                    "MEDIUM"
            ));
        }
        report.getRecommendations().add(new SecurityReport.Recommendation(
            "Hardware 2FA / FIDO2 Keys",
            "Enable FIDO2/WebAuthn hardware security keys on critical accounts like AWS and GitHub.",
            "Learn More",
            "BEST PRACTICE"
        ));

        return report;
    }

    @Override
    public void toggleFavorite(String id) {
        Credential c = credentials.get(id);
        if (c != null) {
            c.setFavorite(!c.isFavorite());
            notifyChanged();
        }
    }

    @Override
    public void addVaultChangeListener(VaultChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    @Override
    public void removeVaultChangeListener(VaultChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyChanged() {
        for (VaultChangeListener listener : listeners) {
            listener.onVaultChanged();
        }
    }
}
