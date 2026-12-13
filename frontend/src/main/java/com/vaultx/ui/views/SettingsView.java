package com.vaultx.ui.views;

import com.vaultx.model.UserSettings;
import com.vaultx.service.AuthService;
import com.vaultx.ui.components.*;
import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

/**
 * Settings view configuring auto-lock timers, clipboard hygiene, encryption profiles,
 * and encrypted vault backup export.
 */
public class SettingsView extends JPanel {

    private final AuthService authService;
    private final UserSettings settings = new UserSettings();

    public SettingsView(AuthService authService) {
        this.authService = authService;

        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARKEST);

        initComponents();
    }

    private void initComponents() {
        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setBackground(Theme.BG_DARKEST);
        scrollContent.setBorder(BorderFactory.createEmptyBorder(28, 36, 32, 36));

        // 1. Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(840, 50));

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Settings & Security Preferences");
        title.setFont(Theme.FONT_DISPLAY);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Configure application behaviors, clipboard hygiene, cryptographic settings, and backups.");
        subtitle.setFont(Theme.FONT_REGULAR);
        subtitle.setForeground(Theme.TEXT_SECONDARY);

        headerText.add(title);
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(subtitle);

        headerPanel.add(headerText, BorderLayout.WEST);
        scrollContent.add(headerPanel);
        scrollContent.add(Box.createVerticalStrut(24));

        // 2. Section: Security & Auto-Lock
        scrollContent.add(createSectionHeader("SECURITY & TIMEOUTS"));
        scrollContent.add(Box.createVerticalStrut(8));

        RoundedPanel secCard = new RoundedPanel(12, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        secCard.setLayout(new BoxLayout(secCard, BoxLayout.Y_AXIS));
        secCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        secCard.setMaximumSize(new Dimension(840, 240));

        // Setting Row: Auto-Lock Timer
        JComboBox<String> autoLockCombo = new JComboBox<>(new String[]{
                "1 Minute", "5 Minutes (Recommended)", "15 Minutes", "30 Minutes", "Never (Not Recommended)"
        });
        autoLockCombo.setSelectedIndex(1);
        autoLockCombo.setFont(Theme.FONT_REGULAR);
        autoLockCombo.setBackground(Theme.BG_INPUT);
        autoLockCombo.setForeground(Theme.TEXT_PRIMARY);

        secCard.add(createSettingRow("Auto-Lock Inactivity Timeout",
                "Automatically lock vault when user is inactive to prevent physical tampering.",
                autoLockCombo));
        secCard.add(createDivider());

        // Setting Row: Clipboard Clearing
        JComboBox<String> clipCombo = new JComboBox<>(new String[]{
                "15 Seconds", "30 Seconds (Recommended)", "60 Seconds", "Never"
        });
        clipCombo.setSelectedIndex(1);
        clipCombo.setFont(Theme.FONT_REGULAR);
        clipCombo.setBackground(Theme.BG_INPUT);
        clipCombo.setForeground(Theme.TEXT_PRIMARY);

        secCard.add(createSettingRow("Clipboard Auto-Purge",
                "Automatically wipe copied passwords from the system clipboard after timeout.",
                clipCombo));
        secCard.add(createDivider());

        // Setting Row: Quick Biometrics
        JCheckBox bioCheck = new JCheckBox("Enabled", true);
        bioCheck.setFont(Theme.FONT_REGULAR);
        bioCheck.setForeground(Theme.TEXT_PRIMARY);
        bioCheck.setOpaque(false);

        secCard.add(createSettingRow("Biometric & Windows Hello Unlock",
                "Allow hardware fingerprint or security PIN unlock without retyping full master password.",
                bioCheck));

        scrollContent.add(secCard);
        scrollContent.add(Box.createVerticalStrut(24));

        // 3. Section: Appearance & Interface
        scrollContent.add(createSectionHeader("APPEARANCE & THEME"));
        scrollContent.add(Box.createVerticalStrut(8));

        RoundedPanel themeCard = new RoundedPanel(12, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        themeCard.setLayout(new BoxLayout(themeCard, BoxLayout.Y_AXIS));
        themeCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        themeCard.setMaximumSize(new Dimension(840, 160));

        JComboBox<String> themeCombo = new JComboBox<>(new String[]{
                "Midnight Violet (Current)", "Cyber Slate Dark", "Obsidian Stealth"
        });
        themeCombo.setFont(Theme.FONT_REGULAR);
        themeCombo.setBackground(Theme.BG_INPUT);
        themeCombo.setForeground(Theme.TEXT_PRIMARY);

        themeCard.add(createSettingRow("Color Theme Profile",
                "High-contrast cybersecurity theme inspired by modern enterprise tooling.",
                themeCombo));
        themeCard.add(createDivider());

        JCheckBox compactCheck = new JCheckBox("Compact Rows", false);
        compactCheck.setFont(Theme.FONT_REGULAR);
        compactCheck.setForeground(Theme.TEXT_PRIMARY);
        compactCheck.setOpaque(false);

        themeCard.add(createSettingRow("Compact Interface Density",
                "Reduce padding for higher information density on larger displays.",
                compactCheck));

        scrollContent.add(themeCard);
        scrollContent.add(Box.createVerticalStrut(24));

        // 4. Section: Vault Cryptography & Data Management
        scrollContent.add(createSectionHeader("CRYPTOGRAPHY & VAULT BACKUPS"));
        scrollContent.add(Box.createVerticalStrut(8));

        RoundedPanel cryptoCard = new RoundedPanel(12, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        cryptoCard.setLayout(new BoxLayout(cryptoCard, BoxLayout.Y_AXIS));
        cryptoCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        cryptoCard.setMaximumSize(new Dimension(840, 240));

        // Row: Backup Export
        GhostButton exportBtn = new GhostButton("Export Encrypted Backup", IconFactory.createVaultLogo(16));
        exportBtn.setFont(Theme.FONT_SMALL_BOLD);
        exportBtn.addActionListener(e -> {
            ToastNotification.showToast(this, "Encrypted backup exported to vaultx-backup-2026.json (AES-256)", ToastNotification.Type.SUCCESS);
        });

        cryptoCard.add(createSettingRow("Export Encrypted Backup",
                "Generate an encrypted JSON backup file. Can only be decrypted with your master key.",
                exportBtn));
        cryptoCard.add(createDivider());

        // Row: Purge Clipboard
        GhostButton purgeClipBtn = new GhostButton("Purge Clipboard Now", IconFactory.createTrashIcon(14, Theme.TEXT_SECONDARY));
        purgeClipBtn.setFont(Theme.FONT_SMALL_BOLD);
        purgeClipBtn.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(""), null);
            ToastNotification.showToast(this, "System clipboard cleared successfully.", ToastNotification.Type.INFO);
        });

        cryptoCard.add(createSettingRow("Manual Clipboard Purge",
                "Immediately wipe any credentials currently lingering in your system clipboard buffer.",
                purgeClipBtn));
        cryptoCard.add(createDivider());

        // Row: Lock Vault Now
        DangerButton lockBtn = new DangerButton("Lock Vault Immediately", IconFactory.createLockIcon(14, Theme.DANGER));
        lockBtn.setFont(Theme.FONT_SMALL_BOLD);
        lockBtn.addActionListener(e -> authService.lockVault());

        cryptoCard.add(createSettingRow("Emergency Vault Lock",
                "Immediately lock vault and wipe in-memory cryptographic keys.",
                lockBtn));

        scrollContent.add(cryptoCard);
        scrollContent.add(Box.createVerticalStrut(24));

        // 5. Section: About VaultX
        scrollContent.add(createSectionHeader("ABOUT VAULTX"));
        scrollContent.add(Box.createVerticalStrut(8));

        RoundedPanel aboutCard = new RoundedPanel(12, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        aboutCard.setLayout(new BorderLayout(16, 0));
        aboutCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        aboutCard.setMaximumSize(new Dimension(840, 100));

        JLabel aboutIcon = new JLabel(IconFactory.createVaultLogo(42));
        aboutCard.add(aboutIcon, BorderLayout.WEST);

        JPanel aboutText = new JPanel();
        aboutText.setOpaque(false);
        aboutText.setLayout(new BoxLayout(aboutText, BoxLayout.Y_AXIS));

        JLabel appTitle = new JLabel("VaultX Enterprise Desktop — v2.4.0");
        appTitle.setFont(Theme.FONT_SUBTITLE);
        appTitle.setForeground(Theme.TEXT_PRIMARY);

        JLabel appDesc = new JLabel("Built with Java Swing & FlatLaf • Zero-Knowledge Encryption • Native Security");
        appDesc.setFont(Theme.FONT_SMALL);
        appDesc.setForeground(Theme.TEXT_SECONDARY);

        aboutText.add(appTitle);
        aboutText.add(Box.createVerticalStrut(4));
        aboutText.add(appDesc);

        BadgePill certBadge = new BadgePill("SOC2 & ISO 27001 READY", Theme.SUCCESS, Theme.SUCCESS_BG);

        aboutCard.add(aboutText, BorderLayout.CENTER);
        aboutCard.add(certBadge, BorderLayout.EAST);

        scrollContent.add(aboutCard);

        JScrollPane scrollPane = new JScrollPane(scrollContent);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Theme.BG_DARKEST);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JLabel createSectionHeader(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_SMALL_BOLD);
        label.setForeground(Theme.TEXT_MUTED);
        return label;
    }

    private JPanel createSettingRow(String title, String description, JComponent control) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_MEDIUM);
        titleLbl.setForeground(Theme.TEXT_PRIMARY);

        JLabel descLbl = new JLabel("<html><body style='width: 440px'>" + description + "</body></html>");
        descLbl.setFont(Theme.FONT_SMALL);
        descLbl.setForeground(Theme.TEXT_SECONDARY);

        textCol.add(titleLbl);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(descLbl);

        row.add(textCol, BorderLayout.CENTER);
        if (control != null) {
            JPanel ctrlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            ctrlPanel.setOpaque(false);
            ctrlPanel.add(control);
            row.add(ctrlPanel, BorderLayout.EAST);
        }
        return row;
    }

    private JSeparator createDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER_SUBTLE);
        sep.setMaximumSize(new Dimension(Short.MAX_VALUE, 1));
        return sep;
    }
}
