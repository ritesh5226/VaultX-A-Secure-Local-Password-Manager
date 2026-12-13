package com.vaultx.ui.views;

import com.vaultx.service.AuthService;
import com.vaultx.ui.components.BadgePill;
import com.vaultx.ui.components.ModernPasswordField;
import com.vaultx.ui.components.PrimaryButton;
import com.vaultx.ui.components.RoundedPanel;
import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * World-class master password login screen with glowing shield emblem and zero-knowledge architecture.
 */
public class LoginView extends JPanel {

    private final AuthService authService;
    private final Consumer<Void> onLoginSuccess;

    private ModernPasswordField passwordField;
    private PrimaryButton unlockButton;
    private JLabel errorLabel;
    private JLabel capsLockIndicator;

    public LoginView(AuthService authService, Consumer<Void> onLoginSuccess) {
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;

        setLayout(new GridBagLayout());
        setBackground(Theme.BG_DARKEST);

        initComponents();
    }

    private void initComponents() {
        // Centered Card with subtle border and generous padding
        RoundedPanel card = new RoundedPanel(18, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(40, 48, 36, 48));
        card.setPreferredSize(new Dimension(500, 580));

        // 1. Logo & Branding
        JLabel logoLabel = new JLabel(IconFactory.createVaultLogo(68));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel brandTitle = new JLabel("VaultX");
        brandTitle.setFont(new Font(Theme.FONT_DISPLAY.getFamily(), Font.BOLD, 26));
        brandTitle.setForeground(Theme.TEXT_PRIMARY);
        brandTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        BadgePill badge = new BadgePill("ENTERPRISE ZERO-KNOWLEDGE VAULT", Theme.TEXT_ACCENT, new Color(0x31, 0x2E, 0x81), Theme.ACCENT_PRIMARY);
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Enter your master password to decrypt your personal vault.");
        subtitle.setFont(Theme.FONT_REGULAR);
        subtitle.setForeground(Theme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 2. Password Field Container
        JPanel inputContainer = new JPanel();
        inputContainer.setOpaque(false);
        inputContainer.setLayout(new BoxLayout(inputContainer, BoxLayout.Y_AXIS));
        inputContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputContainer.setMaximumSize(new Dimension(400, 48));
        inputContainer.setPreferredSize(new Dimension(400, 48));

        passwordField = new ModernPasswordField("Master Password");
        inputContainer.add(passwordField);

        // Caps Lock Indicator
        capsLockIndicator = new JLabel("Caps Lock is currently enabled", IconFactory.createWarningIcon(14, Theme.WARNING), SwingConstants.CENTER);
        capsLockIndicator.setFont(Theme.FONT_SMALL_BOLD);
        capsLockIndicator.setForeground(Theme.WARNING);
        capsLockIndicator.setVisible(false);
        capsLockIndicator.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Error Banner
        errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 3. Unlock Button
        unlockButton = new PrimaryButton("Unlock Encrypted Vault", IconFactory.createUnlockIcon(18, Color.WHITE));
        unlockButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        unlockButton.setMaximumSize(new Dimension(400, 44));
        unlockButton.setPreferredSize(new Dimension(400, 44));
        unlockButton.addActionListener(e -> attemptLogin());

        // 4. Demo Helper Pill
        JPanel demoHelper = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        demoHelper.setOpaque(false);
        demoHelper.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel demoHint = new JLabel("Demo Master Password: ");
        demoHint.setFont(Theme.FONT_SMALL);
        demoHint.setForeground(Theme.TEXT_MUTED);

        JLabel demoCode = new JLabel("vaultx123");
        demoCode.setFont(Theme.FONT_MONO);
        demoCode.setForeground(Theme.ACCENT_CYAN);
        demoCode.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        demoCode.setToolTipText("Click to auto-fill demo password");
        demoCode.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                passwordField.setPassword("vaultx123");
                errorLabel.setText(" ");
                passwordField.getInnerField().requestFocusInWindow();
            }
        });

        demoHelper.add(demoHint);
        demoHelper.add(demoCode);

        // 5. Security Architecture Badges (Pure vector icons, NO broken emojis)
        JPanel securityBadges = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        securityBadges.setOpaque(false);
        securityBadges.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel badge1 = new JLabel("AES-256-GCM", IconFactory.createLockIcon(14, Theme.TEXT_MUTED), SwingConstants.LEFT);
        badge1.setFont(Theme.FONT_SMALL);
        badge1.setForeground(Theme.TEXT_MUTED);

        JLabel badge2 = new JLabel("Argon2id Key Derivation", IconFactory.createGeneratorIcon(14, Theme.TEXT_MUTED), SwingConstants.LEFT);
        badge2.setFont(Theme.FONT_SMALL);
        badge2.setForeground(Theme.TEXT_MUTED);

        JLabel badge3 = new JLabel("Zero-Knowledge", IconFactory.createSecurityShieldIcon(14, Theme.TEXT_MUTED), SwingConstants.LEFT);
        badge3.setFont(Theme.FONT_SMALL);
        badge3.setForeground(Theme.TEXT_MUTED);

        securityBadges.add(badge1);
        securityBadges.add(badge2);
        securityBadges.add(badge3);

        // Assemble Card
        card.add(logoLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(brandTitle);
        card.add(Box.createVerticalStrut(8));
        card.add(badge);
        card.add(Box.createVerticalStrut(14));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(26));
        card.add(inputContainer);
        card.add(Box.createVerticalStrut(6));
        card.add(capsLockIndicator);
        card.add(Box.createVerticalStrut(2));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(unlockButton);
        card.add(Box.createVerticalStrut(16));
        card.add(demoHelper);
        card.add(Box.createVerticalStrut(26));
        card.add(securityBadges);

        add(card);

        // Enter key & Caps Lock listener
        passwordField.getInnerField().addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    attemptLogin();
                }
                boolean caps = Toolkit.getDefaultToolkit().getLockingKeyState(KeyEvent.VK_CAPS_LOCK);
                capsLockIndicator.setVisible(caps);
            }
        });
    }

    private void attemptLogin() {
        char[] password = passwordField.getPassword();
        if (password.length == 0) {
            errorLabel.setText("Please enter your master password.");
            return;
        }

        unlockButton.setEnabled(false);
        unlockButton.setText("Verifying Master Key...");

        Timer timer = new Timer(300, e -> {
            boolean success = authService.authenticate(password);
            unlockButton.setEnabled(true);
            unlockButton.setText("Unlock Encrypted Vault");

            if (success) {
                errorLabel.setText(" ");
                passwordField.setPassword("");
                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(null);
                }
            } else {
                errorLabel.setText("Incorrect master password. Please verify and try again.");
                passwordField.setPassword("");
                passwordField.getInnerField().requestFocusInWindow();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    public void resetView() {
        passwordField.setPassword("");
        errorLabel.setText(" ");
        unlockButton.setEnabled(true);
        unlockButton.setText("Unlock Encrypted Vault");
    }
}
