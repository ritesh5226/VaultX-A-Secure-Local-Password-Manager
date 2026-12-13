package com.vaultx.ui.views;

import com.vaultx.model.Credential;
import com.vaultx.model.GeneratorOptions;
import com.vaultx.model.PasswordStrength;
import com.vaultx.service.PasswordGeneratorService;
import com.vaultx.service.VaultService;
import com.vaultx.ui.components.*;
import com.vaultx.ui.dialogs.AddEditCredentialDialog;
import com.vaultx.ui.theme.IconFactory;
import com.vaultx.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

/**
 * World-class password generator with entropy calculation, criteria options,
 * and seamless clipboard & vault integration.
 */
public class GeneratorView extends JPanel {

    private final PasswordGeneratorService generatorService;
    private final VaultService vaultService;

    // Password Output Display
    private JLabel passwordDisplay;
    private JLabel entropyLabel;
    private JPanel strengthBar;
    private BadgePill strengthPill;

    // Controls
    private JSlider lengthSlider;
    private JLabel lengthValueLabel;
    private JCheckBox upperBox;
    private JCheckBox lowerBox;
    private JCheckBox numberBox;
    private JCheckBox symbolBox;
    private JCheckBox ambiguousBox;

    private String currentPassword = "";

    public GeneratorView(PasswordGeneratorService generatorService, VaultService vaultService) {
        this.generatorService = generatorService;
        this.vaultService = vaultService;

        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARKEST);

        initComponents();
        generateNewPassword();
    }

    private void initComponents() {
        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setBackground(Theme.BG_DARKEST);
        scrollContent.setBorder(BorderFactory.createEmptyBorder(28, 36, 32, 36));

        // 1. Header (Responsive without clipping)
        JPanel headerPanel = new JPanel(new BorderLayout(16, 0));
        headerPanel.setOpaque(false);

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Password Generator");
        title.setFont(Theme.FONT_DISPLAY);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Generate cryptographically secure passwords resistant to automated dictionary attacks.");
        subtitle.setFont(Theme.FONT_REGULAR);
        subtitle.setForeground(Theme.TEXT_SECONDARY);

        headerText.add(title);
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(subtitle);

        headerPanel.add(headerText, BorderLayout.WEST);
        scrollContent.add(headerPanel);
        scrollContent.add(Box.createVerticalStrut(24));

        // 2. Large Password Display Card
        RoundedPanel displayCard = new RoundedPanel(14, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        displayCard.setLayout(new BorderLayout(18, 16));
        displayCard.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        passwordDisplay = new JLabel("Generating secure key...");
        passwordDisplay.setFont(Theme.FONT_MONO_LARGE);
        passwordDisplay.setForeground(Theme.TEXT_PRIMARY);

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionButtons.setOpaque(false);

        GhostButton regenBtn = new GhostButton("Regenerate", IconFactory.createRefreshIcon(16, Theme.TEXT_PRIMARY));
        regenBtn.addActionListener(e -> generateNewPassword());

        PrimaryButton copyBtn = new PrimaryButton("Copy Password", IconFactory.createCopyIcon(16, Color.WHITE));
        copyBtn.addActionListener(e -> copyPasswordToClipboard());

        actionButtons.add(regenBtn);
        actionButtons.add(copyBtn);

        displayCard.add(passwordDisplay, BorderLayout.CENTER);
        displayCard.add(actionButtons, BorderLayout.EAST);

        // Strength & Entropy Meter Bar (Bottom of card)
        JPanel strengthFooter = new JPanel(new BorderLayout(16, 0));
        strengthFooter.setOpaque(false);

        strengthBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.applyQualityRendering(g2);
                int w = getWidth();
                int h = getHeight();

                PasswordStrength str = generatorService.calculateStrength(currentPassword);
                int segments = 5;
                int gap = 6;
                int segW = (w - (gap * (segments - 1))) / segments;
                int active = currentPassword.isEmpty() ? 0 : str.getLevel();

                for (int i = 0; i < segments; i++) {
                    int x = i * (segW + gap);
                    g2.setColor(i < active ? str.getColor() : Theme.BORDER_SUBTLE);
                    g2.fillRoundRect(x, 0, segW, h, 4, 4);
                }
                g2.dispose();
            }
        };
        strengthBar.setPreferredSize(new Dimension(300, 6));
        strengthBar.setOpaque(false);

        JPanel strengthMeta = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        strengthMeta.setOpaque(false);

        strengthPill = new BadgePill("VERY STRONG", Theme.SUCCESS, Theme.SUCCESS_BG);
        entropyLabel = new JLabel("128-bit entropy");
        entropyLabel.setFont(Theme.FONT_SMALL);
        entropyLabel.setForeground(Theme.TEXT_MUTED);

        strengthMeta.add(entropyLabel);
        strengthMeta.add(strengthPill);

        strengthFooter.add(strengthBar, BorderLayout.CENTER);
        strengthFooter.add(strengthMeta, BorderLayout.EAST);

        displayCard.add(strengthFooter, BorderLayout.SOUTH);
        scrollContent.add(displayCard);
        scrollContent.add(Box.createVerticalStrut(24));

        // 3. Settings & Criteria Card
        RoundedPanel optionsCard = new RoundedPanel(14, Theme.BG_PANEL, Theme.BORDER_SUBTLE, 1);
        optionsCard.setLayout(new BorderLayout(0, 18));
        optionsCard.setBorder(BorderFactory.createEmptyBorder(22, 28, 24, 28));

        JLabel optTitle = new JLabel("CRITERIA & SECURITY CONSTRAINTS");
        optTitle.setFont(Theme.FONT_SMALL_BOLD);
        optTitle.setForeground(Theme.TEXT_MUTED);
        optionsCard.add(optTitle, BorderLayout.NORTH);

        JPanel optionsBody = new JPanel();
        optionsBody.setOpaque(false);
        optionsBody.setLayout(new BoxLayout(optionsBody, BoxLayout.Y_AXIS));

        // Length Slider Row
        JPanel lengthRow = new JPanel(new BorderLayout(14, 0));
        lengthRow.setOpaque(false);

        JLabel lengthTitle = new JLabel("Password Length:");
        lengthTitle.setFont(Theme.FONT_MEDIUM);
        lengthTitle.setForeground(Theme.TEXT_PRIMARY);

        lengthValueLabel = new JLabel("20");
        lengthValueLabel.setFont(new Font(Theme.FONT_DISPLAY.getFamily(), Font.BOLD, 20));
        lengthValueLabel.setForeground(Theme.ACCENT_CYAN);

        lengthSlider = new JSlider(8, 64, 20);
        lengthSlider.setOpaque(false);
        lengthSlider.setBackground(Theme.BG_PANEL);
        lengthSlider.setForeground(Theme.ACCENT_PRIMARY);
        lengthSlider.addChangeListener(e -> {
            lengthValueLabel.setText(String.valueOf(lengthSlider.getValue()));
            generateNewPassword();
        });

        lengthRow.add(lengthTitle, BorderLayout.WEST);
        lengthRow.add(lengthSlider, BorderLayout.CENTER);
        lengthRow.add(lengthValueLabel, BorderLayout.EAST);
        optionsBody.add(lengthRow);
        optionsBody.add(Box.createVerticalStrut(18));

        // Checkbox Grid (2 columns with generous spacing)
        JPanel checkGrid = new JPanel(new GridLayout(3, 2, 24, 12));
        checkGrid.setOpaque(false);

        upperBox = createOptionCheckbox("Uppercase Letters (A-Z)", true);
        lowerBox = createOptionCheckbox("Lowercase Letters (a-z)", true);
        numberBox = createOptionCheckbox("Numbers (0-9)", true);
        symbolBox = createOptionCheckbox("Special Symbols (!@#$%^&*)", true);
        ambiguousBox = createOptionCheckbox("Avoid Ambiguous Characters (l, 1, I, O, 0)", true);

        checkGrid.add(upperBox);
        checkGrid.add(lowerBox);
        checkGrid.add(numberBox);
        checkGrid.add(symbolBox);
        checkGrid.add(ambiguousBox);

        optionsBody.add(checkGrid);
        optionsCard.add(optionsBody, BorderLayout.CENTER);

        // Footer: Save to Vault Shortcut
        JPanel optionsFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
        optionsFooter.setOpaque(false);

        GhostButton saveAsCredBtn = new GhostButton("+ Save Directly into Vault...", IconFactory.createVaultKeyIcon(16, Theme.TEXT_PRIMARY));
        saveAsCredBtn.addActionListener(e -> saveDirectlyToVault());
        optionsFooter.add(saveAsCredBtn);
        optionsCard.add(optionsFooter, BorderLayout.SOUTH);

        scrollContent.add(optionsCard);

        JScrollPane scrollPane = new JScrollPane(scrollContent);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Theme.BG_DARKEST);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JCheckBox createOptionCheckbox(String label, boolean initial) {
        JCheckBox cb = new JCheckBox(label, initial);
        cb.setFont(Theme.FONT_REGULAR);
        cb.setForeground(Theme.TEXT_PRIMARY);
        cb.setOpaque(false);
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cb.addActionListener(e -> generateNewPassword());
        return cb;
    }

    private void generateNewPassword() {
        GeneratorOptions opts = new GeneratorOptions(
                lengthSlider.getValue(),
                upperBox.isSelected(),
                lowerBox.isSelected(),
                numberBox.isSelected(),
                symbolBox.isSelected(),
                ambiguousBox.isSelected()
        );

        currentPassword = generatorService.generate(opts);
        passwordDisplay.setText(currentPassword);

        PasswordStrength strength = generatorService.calculateStrength(currentPassword);
        int entropy = generatorService.calculateEntropyBits(currentPassword);

        strengthPill.setText(strength.getLabel().toUpperCase());
        strengthPill.setColors(strength.getColor(),
                new Color(strength.getColor().getRed(), strength.getColor().getGreen(), strength.getColor().getBlue(), 35),
                null);

        entropyLabel.setText(entropy + "-bit cryptographic entropy");
        strengthBar.repaint();
    }

    private void copyPasswordToClipboard() {
        if (currentPassword == null || currentPassword.isEmpty()) return;
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(currentPassword), null);
        ToastNotification.showToast(this, "Generated password copied to clipboard!", ToastNotification.Type.SUCCESS);
    }

    private void saveDirectlyToVault() {
        Credential cred = new Credential();
        cred.setPassword(currentPassword);
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        AddEditCredentialDialog dialog = new AddEditCredentialDialog(owner, cred, generatorService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            vaultService.saveCredential(dialog.getCredential());
            ToastNotification.showToast(this, "Credential saved into your vault!", ToastNotification.Type.SUCCESS);
        }
    }
}
